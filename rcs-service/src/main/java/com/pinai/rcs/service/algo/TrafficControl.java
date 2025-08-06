package com.pinai.rcs.service.algo;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.pinai.rcs.common.cache.CacheManager;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.common.exception.RcsException;
import com.pinai.rcs.common.processor.TransactionPostProcessor;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.dto.AloneMoveTaskReceiveDto;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.entity.dto.VehicleTrafficControl;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.service.AlgoService;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.TaskService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class TrafficControl {

    @Autowired
    private CacheManager cacheManager;
    @Autowired
    private AlgoService algoService;
    @Autowired
    private PointService pointService;
    @Autowired
    private VehicleOperationService vehicleOperationService;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private TransactionPostProcessor transactionPostProcessor;
    @Autowired
    private TaskService taskService;
    @Autowired
    private EventProducer eventProducer;

    private final ThreadPoolExecutor vehAloneMoveExecuteThreadPool
            = new ThreadPoolExecutor(0, 1, 1, TimeUnit.MINUTES,
            new LinkedBlockingQueue<>(), ThreadFactoryBuilder.create().setNamePrefix("alone-move-execute-").build());

    /**
     * 重新路径规划后，需要等待的时间
     */
    private static final int REROUTED_WAIT_TIME = 2000;

    /**
     * 车辆等待超时时间，超过这个时间就需要重新路径规划
     */
    private static final int WAITING_TIMEOUT = 10000;

    /**
     * 优先重新路径规划的时间
     */
    private static final int PRIORITY_REROUTE_TIME = 3000;

    /**
     * 动态锁定的点
     */
    private static final int DYNAMIC_LOCK_POINT_NUM = 4;

    /**
     * 车辆消失最长时间，如果车辆突然消失，且没有超过这个时间，则先用上次的数据来处理
     */
    private static final int VEHICLE_DISAPPEAR_TIMEOUT = 60000;

    /**
     * 同一指令间隔
     */
    private static final int VEHICLE_SAME_COMMAND_INTERVAL = 30000;


    /**
     * 车辆ID对应车辆信息map
     * key：车辆ID
     * value：车辆信息
     */
    private final Map<String, VehicleAlgDto> vehicleMap = new HashMap<>();

    /**
     * 锁定的点与车辆ID对应map
     * key：点坐标
     * value：车辆ID
     */
    private final Map<Coordinate, String> pointLockMap = new HashMap<>();

    /**
     * 交通管制需要用到的车辆信息
     * key：车辆ID
     * value：车辆交通管制信息
     */
    private Map<String, VehicleTrafficControl> vehicleTrafficControlMap = new HashMap<>();

    private boolean init() {
        // 初始化
        vehicleMap.clear();
        pointLockMap.clear();
        vehicleTrafficControlMap.clear();

        // 获取所有启用中的车辆信息
        List<VehicleAlgDto> allVehicle = algoService.getAllAgv();
        if (CollectionUtil.isEmpty(allVehicle)) {
            log.debug("未获取到车辆，交通管制执行结束");
            return false;
        }

        // 如果没有执行中的车辆，则不操作
        boolean hasExecutionVehicle = allVehicle.stream().anyMatch(vehicle -> VehicleStateInfo.EXECUTING.equals(vehicle.getRealState()));
        if (!hasExecutionVehicle) {
            return false;
        }

        for (VehicleAlgDto vehicle : allVehicle) {
            vehicleMap.put(vehicle.getVehicleId(), vehicle);
        }

        // 获取车辆信息
        Map<String, VehicleTrafficControl> map = cacheManager.getMap(CacheKeyPrefixEnum.VEHICLE_TRAFFIC_CONTROL.getPrefix());
        if(!map.isEmpty()){
            vehicleTrafficControlMap.putAll(map);
        }else{
            log.info("车辆信息数据为空");
        }
        // 绑定锁定点和车辆的关系
        for (Map.Entry<String, VehicleTrafficControl> vehicleTrafficControlEntry : vehicleTrafficControlMap.entrySet()) {
            VehicleTrafficControl vehicleTrafficControl = vehicleTrafficControlEntry.getValue();
            Set<Coordinate> lockPointList = vehicleTrafficControl.getLockPointList();
            if (CollectionUtil.isEmpty(lockPointList)) {
                continue;
            }
            for (Coordinate lockPoint : lockPointList) {
                pointLockMap.put(lockPoint, vehicleTrafficControlEntry.getKey());
            }
        }

        return true;
    }

    public void trafficControl() {
        // 如果是停止状态，则不操作
        String agvTaskOperationStatus = taskService.getTaskOperationStatus(DeviceTypeEnum.AGV.getDeviceType());
        if (TaskOperationStatusEnum.STOP.getStatus().equals(agvTaskOperationStatus)) {
            return;
        }

        long startTime = System.currentTimeMillis();

        // 初始化数据
        if (!init()) {
            return;
        }

        // 处理车辆突然消失的场景
        //this.handleVehicleDisappearSuddenly();

        // 循环所有被锁定的点，清除被锁定，但是找不到小车或者小车已经走过去的点
        this.removeUnessentialPoint();

        // 锁定车辆当前点
        this.lockVehicleCurrentPoint();

        // 锁点，发送移动指令
        this.sendInstruction();

        long endTime = System.currentTimeMillis();
        log.debug("交通管制耗时：{} ms", (endTime - startTime));
    }

    /**
     * 处理车辆突然消失
     * 如果车辆突然消失，判断如果没有超出消失的最长时间，则先用上次的数据来计算；
     * 否则就删除当前数据
     */
    private void handleVehicleDisappearSuddenly() {
        for (VehicleAlgDto vehicle : vehicleMap.values()) {
            // 如果上次也没有获取到，则不处理
            if (!vehicleTrafficControlMap.containsKey(vehicle.getVehicleId())) {
                continue;
            }
            VehicleTrafficControl vehicleTrafficControl = getVehicleTrafficControl(vehicle.getVehicleId());
            if (vehicleTrafficControl.getLastMessage() == null) {
                continue;
            }
            // 还有心跳位置，则不处理
            if (vehicle.getX() != null && vehicle.getY() != null) {
                vehicleTrafficControl.setDisappearTime(null);
                vehicleTrafficControl.setLastMessage(vehicle);
                continue;
            }
            // 如果上次没有消失，则保存当先消失时间，并且获取上次的数据
            Long disappearTime = vehicleTrafficControl.getDisappearTime();
            if (disappearTime == null) {
                vehicleTrafficControl.setDisappearTime(System.currentTimeMillis());
            }
            // 如果上次也消失了，则判断是否超时
            if (System.currentTimeMillis() - disappearTime < VEHICLE_DISAPPEAR_TIMEOUT) {
                vehicle = getLastMessage(vehicleTrafficControl);
                vehicleMap.put(vehicle.getVehicleId(), vehicle);
            }
        }
    }

    /**
     * 获取上一次的车辆信息
     *
     * @param vehicleTrafficControl
     * @return 车辆信息
     */
    private VehicleAlgDto getLastMessage(VehicleTrafficControl vehicleTrafficControl) {
        VehicleAlgDto lastMessage = vehicleTrafficControl.getLastMessage();
        lastMessage.setState(VehicleStateInfo.IDLE);
        return lastMessage;
    }

    private void removeLockPoint(Collection<Coordinate> lockPointList) {
        if (CollectionUtil.isEmpty(lockPointList)) {
            return;
        }
        for (Coordinate lockPoint : lockPointList) {
            pointLockMap.remove(lockPoint);
        }
    }

    /**
     * 取消锁定不必要的点
     * 1.车辆没有找到
     * 2.车辆没有路径，或者车辆不在路径上面
     * 3.车辆状态异常
     * 4.当前点车辆已经走过
     */
    private void removeUnessentialPoint() {
        Iterator<Map.Entry<String, VehicleTrafficControl>> iterator = vehicleTrafficControlMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, VehicleTrafficControl> vehicleTrafficControlEntry = iterator.next();
            String vehicleId = vehicleTrafficControlEntry.getKey();
            VehicleTrafficControl vehicleTrafficControl = vehicleTrafficControlEntry.getValue();
            // 如果当前车没有找到，则删除锁定的点数据
            Set<Coordinate> lockPointList = CollectionUtil
                    .defaultIfEmpty(vehicleTrafficControl.getLockPointList(),Collections.emptySet());
            if (!vehicleMap.containsKey(vehicleId)) {
                this.removeLockPoint(lockPointList);
                iterator.remove();
                continue;
            }
            VehicleAlgDto vehicle = vehicleMap.get(vehicleId);
            // 如果车辆信息找到，但车辆没有路径，或者小车不在路径上，则清除点信息
            List<Coordinate> vehiclePath = vehicle.getPath();
            if (CollectionUtil.isEmpty(vehiclePath)
                    || VehicleStateInfo.ERROR.equals(vehicle.getRealState())
                    || vehicle.getPassCount() == null) {
                this.removeLockPoint(lockPointList);
                iterator.remove();
                continue;
            }
            // 取消锁定已经走过的点
            for (int i = 0; i < vehicle.getPassCount(); i++) {
                Coordinate pathPoint = vehiclePath.get(i);
                boolean vehiclePassed = lockPointList.stream().anyMatch(lockPoint -> lockPoint.equals(pathPoint));
                if (vehiclePassed) {
                    pointLockMap.remove(pathPoint);
                }
            }
            vehicleTrafficControl.setLockPointList(new HashSet<>());
        }
    }

    /**
     * 锁定车辆当前的点
     */
    private void lockVehicleCurrentPoint() {
        for (VehicleAlgDto vehicle : vehicleMap.values()) {
            // 如果获取不到车辆点信息，则不操作
            if (vehicle.getPointInfo() == null) {
                continue;
            }
            Coordinate lockPoint = new Coordinate(vehicle.getPointInfo().getHouseX(), vehicle.getPointInfo().getHouseY());
            this.lockPoint(lockPoint, vehicle.getVehicleId());

            // 如果车辆不在二维码上面，并且车辆状态为异常，则锁定前后两个点
            if (VehicleStateInfo.ERROR.equals(vehicle.getRealState()) && !isAtQrcode(vehicle.getX(), vehicle.getY())) {
                if (CollectionUtil.isNotEmpty(vehicle.getPath()) && vehicle.getPassCount() != null) {
                    Coordinate nextPoint = vehicle.getPath().get(vehicle.getPassCount() + 1);
                    this.lockPoint(nextPoint, vehicle.getVehicleId());
                }
            }

        }
    }

    private void lockPoint(Coordinate lockPoint, String vehicleId) {
        pointLockMap.put(lockPoint, vehicleId);
        VehicleTrafficControl vehicleTrafficControl = getVehicleTrafficControl(vehicleId);
        vehicleTrafficControl.addLockPoint(lockPoint);
        vehicleTrafficControlMap.put(vehicleId, vehicleTrafficControl);
    }

    /**
     * 给车辆发送移动指令
     */
    private void sendInstruction() {
        for (VehicleAlgDto vehicle : vehicleMap.values()) {
            VehicleTrafficControl vehicleTrafficControl = sendInstruction(vehicle);
            vehicleTrafficControlMap.put(vehicle.getVehicleId(), vehicleTrafficControl);
        }
        // 保存数据
        cacheManager.setMap(CacheKeyPrefixEnum.VEHICLE_TRAFFIC_CONTROL.getPrefix(), vehicleTrafficControlMap);
    }

    private VehicleTrafficControl sendInstruction(VehicleAlgDto vehicle) {
        String vehicleId = vehicle.getVehicleId();
        VehicleTrafficControl vehicleTrafficControl = getVehicleTrafficControl(vehicleId);
        // 判断车辆是否可以操作
        if (!vehicleCanInstruct(vehicle)) {
            log.info("小车不可操作：{}",vehicle);
            vehicleTrafficControl.setLastCommandPoint(null);
            vehicleTrafficControl.setVehicleStopTime(null);
            return vehicleTrafficControl;
        }
        // 校验上一次发送命令点是否在当前点之前，主要应对系统重启后，最后一组数据没有保存下来
        Coordinate lastCommandPoint = vehicleTrafficControl.getLastCommandPoint();
        List<Coordinate> path = vehicle.getPath();
        Integer passCount = vehicle.getPassCount();
        for (int i = 0; i < passCount; i++) {
            if (path.get(i).equals(lastCommandPoint)) {
                log.warn("车辆当前点：[ {}, {} ]，上一次命令的点：[ {}, {} ]，上一次命令的点位于当前点之前", vehicle.getX(), vehicle.getY(),
                        vehicleTrafficControl.getLastCommandPoint().getX(), vehicleTrafficControl.getLastCommandPoint().getY());
                vehicleTrafficControl.setLastCommandPoint(null);
            }
        }
        // 判断车辆等待时间是否超时
        Long curTime = System.currentTimeMillis();
        if (vehicleTrafficControl.getVehicleStopTime() != null && curTime - vehicleTrafficControl.getVehicleStopTime() > WAITING_TIMEOUT) {
            log.info("车辆[ {} ]等待超时，需要重新路径规划", vehicleId);
            // 重新路径规划shelfId = null
            reroute(vehicle);
            return vehicleTrafficControl;
        }
        // 判断前方点是否可以通行
        int canPassCount = 0;
        // 当前点
        Coordinate currentPoint = path.get(passCount);
        for (int i = 1; i <= DYNAMIC_LOCK_POINT_NUM; i++) {
            int currentCount = passCount + i;
            if (currentCount >= path.size()) {
                break;
            }
            // 获取该点
            Coordinate point = path.get(currentCount);
            if (pointCanLock(vehicleId, point)) {
                this.lockPoint(point, vehicleId);
                canPassCount++;
                continue;
            }
        }
        if(vehicleTrafficControl.getLastCommandPoint()!=null && !currentPoint.equals(vehicleTrafficControl.getLastCommandPoint())){
            if(passCount!=0){
                //运动中未到达目标点
                return vehicleTrafficControl;
            }
        }
        //目标点
        Coordinate dest = path.get(passCount+canPassCount);
        if (canPassCount == 0) {
            log.info("小车已到达终点");
            return vehicleTrafficControl;
        }
        log.info("小车当前位置：{},小车目标点位:{}",currentPoint,dest);
        // 如果上一次的指令和这次指令发送同一个，并且时间间隔较小，则不发送
        if (dest.equals(vehicleTrafficControl.getLastCommandPoint())  && curTime - vehicleTrafficControl.getLastCommandTime() < VEHICLE_SAME_COMMAND_INTERVAL) {
            return vehicleTrafficControl;
        }

        // 发送移动指令
        sendMoveInstruct(vehicleId, dest, vehicleTrafficControl);
        return vehicleTrafficControl;
    }

    /**
     * 指定车辆ID移动到 dest 点
     *
     * @param vehicleId 车辆ID
     * @param dest      目的地点
     */
    private void sendMoveInstruct(String vehicleId, Coordinate dest, VehicleTrafficControl vehicleTrafficControl) {
        // 发送移动指令
        boolean result = vehicleOperationService.move(dest.getX(), dest.getY(), vehicleId);
        log.info("车辆[ {} ]，发送移动点[ {}, {} ]", vehicleId, dest.getX(), dest.getY());
        if (!result) {
            log.error("车辆[ {} ]发送移动指令失败，移动点[ {}, {} ]", vehicleId, dest.getX(), dest.getY());
            return;
        }

        vehicleTrafficControl.setLastCommandPoint(dest);
        vehicleTrafficControl.setRerouteTime(null);
        vehicleTrafficControl.setVehicleStopTime(null);
    }

    private VehicleTrafficControl getVehicleTrafficControl(String vehicleId) {
        if (vehicleTrafficControlMap.containsKey(vehicleId)) {
            return vehicleTrafficControlMap.get(vehicleId);
        } else {
            VehicleTrafficControl vehicleTrafficControl = new VehicleTrafficControl();
            vehicleTrafficControlMap.put(vehicleId, vehicleTrafficControl);
            return vehicleTrafficControl;
        }
    }

    /**
     * 判断指定点是否可以锁定
     *
     * @param vehicleId 车辆ID
     * @param point     指定点
     * @return 如果指定point点可以锁定，则返回true；否则返回false
     */
    private boolean pointCanLock(String vehicleId, Coordinate point) {
        if (pointLockMap.containsKey(point) && !pointLockMap.get(point).equals(vehicleId)) {
            return false;
        }
        return true;
    }

    /**
     * 发布车辆单车移动
     */
    private void pubVehAloneMove(VehicleAlgDto vehicle) {
        Runnable runnable = () -> {
            // 寻找一个休息点
            PointDO restPoint = pointService.getRestPoint(vehicle.getPointInfo().getId());
            if (restPoint == null) {
                log.error("车辆[ {} ]单车移动失败，未获取到休息点", vehicle.getVehicleId());
                return;
            }
            // 获取到休息点之后，创建单车移动任务
            AloneMoveTaskReceiveDto aloneMoveTaskReceiveDto = AloneMoveTaskReceiveDto.builder()
                    .vehicleId(vehicle.getVehicleId())
                    .mapId(vehicle.getPointInfo().getMapId())
                    .destination(restPoint.getId())
                    .deviceType(DeviceTypeEnum.AGV.getDeviceType())
                    .build();
            try {
                taskService.createAloneMove(aloneMoveTaskReceiveDto);
            } catch (RcsException rcsException) {
                log.error("创建单车移动任务失败，异常编码：[ {} ]，异常描述：[ {} ]", rcsException.getErrorCode(), rcsException.getErrorMessage());
            } catch (Exception e) {
                log.error("创建单车移动任务发生异常", e);
            }
        };
        vehAloneMoveExecuteThreadPool.execute(runnable);
    }

    /**
     * 优先重新路径规划当前车辆
     */
    private void priorityReroutePlan(VehicleAlgDto vehicle) {
        log.info("重新路径规划");
        VehicleTrafficControl vehicleTrafficControl = vehicleTrafficControlMap.get(vehicle.getVehicleId());
        if (vehicleTrafficControl.getVehicleStopTime() != null) {
            return;
        }
        if (isAtQrcode(vehicle.getX(), vehicle.getY())) {
            vehicleTrafficControl.setVehicleStopTime(System.currentTimeMillis() + WAITING_TIMEOUT - PRIORITY_REROUTE_TIME);
        } else {
            vehicleTrafficControl.setVehicleStopTime(System.currentTimeMillis());
        }
    }

    /**
     * 获取车辆路径的下一个点
     *
     * @param vehicle 车辆
     * @return 车辆路径的下一个点
     */
    private Coordinate getNextPoint(VehicleAlgDto vehicle) {
        if (CollectionUtil.isEmpty(vehicle.getPath())
                || vehicle.getPassCount() == null
                || vehicle.getPassCount() >= vehicle.getPath().size() - 1) {
            return null;
        }
        return vehicle.getPath().get(vehicle.getPassCount() + 1);
    }


    /**
     * 判断当前车辆是否能够操作
     *
     * @param vehicle 车辆信息
     * @return 如果可以操作，返回 true，否则返回 false
     */
    private boolean vehicleCanInstruct(VehicleAlgDto vehicle) {
        VehicleTrafficControl vehicleTrafficControl = getVehicleTrafficControl(vehicle.getVehicleId());
        // 判断车辆状态，只有执行中的状态才能控制
        String state = vehicle.getState();
        String realState = vehicle.getRealState();
        //&& VehicleStateInfo.EXECUTING.equals(state) 去掉车辆本身状态判断
        if (!(VehicleStateInfo.EXECUTING.equals(realState) )) {
            return false;
        }
        // 重新路径规划后，需要等待一段时间后再操作
        Long rerouteTime = vehicleTrafficControl.getRerouteTime();
        if (rerouteTime != null && System.currentTimeMillis() - rerouteTime < REROUTED_WAIT_TIME) {
            return false;
        } else {
            vehicleTrafficControl.setRerouteTime(null);
        }
        // 车辆没有路径不操作
        if (CollectionUtil.isEmpty(vehicle.getPath())) {
            return false;
        }
        // 获取路径，如果车辆不在路径上面，则不操作
        if (vehicle.getPassCount() == null) {
            log.error("车辆[ {} ]不在路径上面，x : {} , y : {}", vehicle.getVehicleId(), vehicle.getX(), vehicle.getY());
            return false;
        }
        // 如果车辆已经到达终点，则不操作
        if (vehicle.getPassCount() == vehicle.getPath().size() - 1) {
            return false;
        }

        return true;
    }

    private boolean reroute(VehicleAlgDto vehicleAlgDto) {
        VehicleTrafficControl vehicleTrafficControl = getVehicleTrafficControl(vehicleAlgDto.getVehicleId());
        vehicleTrafficControl.setVehicleStopTime(null);
        // 判断车辆是否在二维码上面
        if (!isAtQrcode(vehicleAlgDto.getX(), vehicleAlgDto.getY())) {
            log.error("车辆[ {} ]需要重新路径规划，但不在二维码上面，车辆坐标[ {}, {} ]", vehicleAlgDto.getVehicleId(), vehicleAlgDto.getX(), vehicleAlgDto.getY());
            return false;
        }
        // 判断车辆是否到达上一次命令的点，如果没有到达的话，则禁止重新路径规划
        if (!arriveLastCommandPoint(vehicleAlgDto)) {
            Coordinate lastCommandPoint = vehicleTrafficControl.getLastCommandPoint();
            log.error("车辆[ {} ]没有到达上次指令的点，上次指令点[ {}, {} ]，当前点[ {}, {} ]",
                    vehicleAlgDto.getVehicleId(), lastCommandPoint.getX(), lastCommandPoint.getY(),
                    vehicleAlgDto.getX(), vehicleAlgDto.getY());
            return false;
        }

        // 修改子任务为待重新路径规划
        int updateSubTaskStatusResult = subtaskRepository.updateSubTaskStatus(vehicleAlgDto.getSubTaskId(),
                TaskStatusEnum.EXECUTION.getStatusCode(), TaskStatusEnum.RE_ROUTE_PLAN.getStatusCode());
        if (updateSubTaskStatusResult < 1) {
            return false;
        }

        // 重新路径规划
        transactionPostProcessor.afterCommit(
                () -> eventProducer.post(IdentifierConstant.REROUTE_PLAN, vehicleAlgDto.getVehicleId()));

        vehicleTrafficControl.setLastCommandPoint(null);
        vehicleTrafficControl.setRerouteTime(System.currentTimeMillis());

        log.info("车辆[ {} ]重新路径规划成功", vehicleAlgDto.getVehicleId());

        return true;
    }

    /**
     * 判断是否在二维码上
     *
     * @param x 车辆真实 x 坐标
     * @param y 车辆真实 y 坐标
     * @return 如果当前坐标在二维码上，则返回true；否则返回false
     */
    private boolean isAtQrcode(int x, int y) {
        return pointService.getPointWithinUncertainty(x, y) != null;
    }

    /**
     * 判断车辆是否到达上一次的指令点
     *
     * @param vehicle 车辆信息
     * @return 如果车辆到达上一次的指令点，则返回true；否则返回false
     */
    private boolean arriveLastCommandPoint(VehicleAlgDto vehicle) {
        VehicleTrafficControl vehicleTrafficControl = getVehicleTrafficControl(vehicle.getVehicleId());
        // 获取上一次的指令点
        Coordinate lastCommandPoint = vehicleTrafficControl.getLastCommandPoint();
        // 如果为null，则说明没有目前没有移动，或者已经重新路径规划过，说明已经到达，则返回true
        if (lastCommandPoint == null) {
            return true;
        }
        // 获取车辆当前点
        PointDO vehiclePoint = vehicle.getPointInfo();
        if (vehiclePoint == null) {
            return false;
        }
        return lastCommandPoint.getX() == vehiclePoint.getHouseX() && lastCommandPoint.getY() == vehiclePoint.getHouseY();
    }
}

