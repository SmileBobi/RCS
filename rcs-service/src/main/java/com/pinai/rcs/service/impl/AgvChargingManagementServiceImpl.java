package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.constant.ChargingQueueEnum;
import com.pinai.rcs.constant.ChargingStateTypeEnum;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.ChargeTaskReceiveDto;
import com.pinai.rcs.entity.dto.StopChargeTaskReceiveDto;
import com.pinai.rcs.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * agv充电管理服务impl
 *
 * @author pinai
 * @date 2021/11/04
 */
@Service
@Slf4j
@DeviceTypeAnnotation(value = DeviceTypeEnum.AGV)
public class AgvChargingManagementServiceImpl implements ChargingManagementService {

    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Autowired
    private ChargerQueueService queueService;

    @Autowired
    private ChargerService chargerService;

    @Autowired
    private PointService pointService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private WarehouseMapService warehouseMapService;

    ///**
    // * 添加充电队列
    // */
    //private void insertChargeQueue(ChargerStrategy strategy) {
    //    int minEqThreshold = strategy.getMinEqThreshold();
    //
    //    //获取启用需要待充电的车辆:待充电状态、空闲状态
    //    List<Vehicle> needChargeVehicle = vehicleService.getNeedChargeVehicle();
    //
    //    if (CollUtil.isEmpty(needChargeVehicle)) {
    //        return;
    //    }
    //
    //    //队列中待充电状态、没绑定充电桩的车辆
    //    //List<ChargerQueue> queueVehicleList = queueService.getAwaitChargeVehicle();
    //    //List<String> queueIds = queueVehicleList.stream().map(ChargerQueue::getVehicleId).collect(Collectors.toList());
    //    //过滤掉已经存在队列中的车辆
    //    //if (CollUtil.isNotEmpty(queueVehicleList)) {
    //    //    List<String> queueIds = queueVehicleList.stream().map(ChargerQueue::getVehicleId).collect(Collectors.toList());
    //    //    needChargeVehicle = needChargeVehicle.stream().filter(item -> !queueIds.contains(item.getVehicleId())).collect(Collectors.toList());
    //    //}
    //
    //    //待充电、空闲车辆ID
    //    List<String> ids = needChargeVehicle.stream().map(Vehicle::getVehicleId).collect(Collectors.toList());
    //
    //    if (CollUtil.isEmpty(ids)) {
    //        log.error("当前没有【待充电】【空闲】状态的车辆");
    //        return;
    //    }
    //
    //    //获取待充电、空闲车辆的实时信息
    //    List<VehicleCurrent> vehicles = vehicleCurrentService.getVehicleCurrentChargerList(ids);
    //
    //    if (CollUtil.isEmpty(vehicles)) {
    //        log.error("获取待充电的车辆实时状态：[ {} ] 失败！", vehicles);
    //        return;
    //    }
    //
    //    //根据电量排序
    //    List<VehicleCurrent> currentList = vehicles.stream().sorted(Comparator.comparing(VehicleCurrent::getEnergyLevel)).collect(Collectors.toList());
    //
    //    List<ChargerQueue> chargerQueueList = new ArrayList<>();
    //
    //    //新增充电队列
    //    for (VehicleCurrent vehicleCurrent : currentList) {
    //
    //        String vehicleId = vehicleCurrent.getVehicleId();
    //        //电量
    //        int energyLevel = Integer.parseInt(vehicleCurrent.getEnergyLevel());
    //
    //        Vehicle vehicle = vehicleService.getVehicleInfo(vehicleId);
    //
    //        //车辆状态
    //        String state = vehicle.getState();
    //
    //        //车辆类型
    //        String deviceType = vehicle.getDeviceType();
    //
    //        //（小车空闲 或 小车待充电中）
    //        if ((VehicleStateInfo.IDLE.equals(state) || VehicleStateInfo.NEED_CHARGING.equals(state))) {
    //
    //            //排除已存在队列中的车辆
    //            List<ChargerQueue> list = queueService.list();
    //
    //            List<String> queueList = list.stream().map(ChargerQueue::getVehicleId).collect(Collectors.toList());
    //
    //            if (queueList.contains(vehicleId)) {
    //                continue;
    //            }
    //
    //            //电量低于最低阈值、加入到充电队列
    //            if (energyLevel < minEqThreshold) {
    //                ChargerQueue chargerQueue = ChargerQueue.builder().vehicleId(vehicleId).kwh(energyLevel).deviceType(deviceType).priority(1).isTop(1).isManual(1).createTime(DateUtil.date()).build();
    //                chargerQueueList.add(chargerQueue);
    //            }
    //
    //        } else {
    //            log.info("小车状态不允许充电，编号为{}的小车电状态为 {}", vehicleId, state);
    //        }
    //    }
    //    if (CollUtil.isNotEmpty(chargerQueueList)) {
    //        boolean saveBatch = queueService.saveBatch(chargerQueueList);
    //        if (saveBatch) {
    //            log.info("添加充电任务队列：[ {} ]", chargerQueueList);
    //        }
    //    }
    //}

    @Override
    public void startVehicleCharging() {
        //获取当前系统启动的AGV地图的AGV充电桩、
        WarehouseMap enableMap = warehouseMapService.getEnableMap();
        if (ObjectUtil.isEmpty(enableMap)) {
            log.info("AGV 当前没有启动的地图");
            return;
        }
        //查询启用地图的空闲充电桩
        Queue<String> idleCharger = chargerService.getMapIdleCharger(enableMap.getId());
        if (idleCharger.isEmpty()) {
            log.error("AGV地图 [ {} ] 没有空闲充电桩！", enableMap.getName());
            return;
        }
        log.info("AGV 空闲充电桩队列编号: [ {} ]", idleCharger);
        //队列中待充电状态、没绑定充电桩的AGV车辆
        List<ChargerQueue> queueList = queueService.getVehicleChargingQueueList(DeviceTypeEnum.AGV.getDeviceType());

        for (ChargerQueue chargerQueue : queueList) {

            if (idleCharger.isEmpty()) {
                break;
            }

            String vehicleId = chargerQueue.getVehicleId();

            String chargerId = idleCharger.poll();

            VehicleCurrent vehicleCurrent = vehicleCurrentService.getById(vehicleId);

            if (ObjectUtil.isEmpty(vehicleCurrent)) {
                log.error("发送充电指令时、查询车辆[ {} ] 实时信息为 null", vehicleId);
                continue;
            }

            //查询车辆当前实时状态、如果当前车辆不是空闲或者待充电的状态、直接执行下一个车辆充电任务
            if ((VehicleStateInfo.IDLE.equals(vehicleCurrent.getState()) || VehicleStateInfo.NEED_CHARGING.equals(vehicleCurrent.getState()))) {

                if (!queueService.chargingQueueBindChargerId(chargerQueue.getId(), chargerId)) {
                    log.error("充电队列 [ {} ] 绑定充电桩异常", chargerQueue.getId());
                    continue;
                }

                log.info("充电队列绑定充电桩 [ {} ] 成功", chargerId);

                if (!chargerService.updateChargerStatus(chargerId, ChargingStateTypeEnum.IDLE.getStateType())) {
                    log.error("充电桩编号[  {} ] 修改状态为待充电状态异常", vehicleId);
                    continue;
                }

                log.info("修改数据库中改充电桩的状态属性，由01(空闲)变为03(等待接入),充电桩编号 [ {} ]", chargerId);

                //小车发送充电主任务
                boolean result = sendChargeTask(vehicleId, chargerId, chargerQueue.getDeviceType());

                if (!result) {
                    //1、恢复充电桩状态为空闲、2、还原充电队列中的充电桩编号为 null
                    log.error("车辆 [ {} ] 发送充电任务失败、 恢复充电桩状态为空闲、充电桩编号 [ {} ] 、还原充电队列的充电编号为 null", vehicleId, chargerId);

                    if (!chargerService.updateChargerStatus(chargerId, ChargingStateTypeEnum.IDLE.getStateType())) {
                        log.error("充电桩编号：[ {} ] 恢复充电桩状态为空闲", chargerId);
                    }

                    if (!queueService.chargingQueueBindChargerId(chargerQueue.getId(), null)) {
                        log.error("充电队列：[ {} ] 恢复充电桩编号为 null", chargerQueue.getId());
                    }
                }
                log.info("小车编号为 {} 分配充电任务成功,充电桩编号 {}", vehicleId, chargerId);
            } else {
                log.error("车辆[ {} ] 不是【空闲】【待充电的状态】、暂不充电", vehicleId);
            }
        }
    }

    @Override
    public void stopVehicleCharging(ChargerStrategy strategy) {
        List<ChargerQueue> queues = queueService.getVehicleChargingQueueList(DeviceTypeEnum.AGV.getDeviceType());
        if (CollUtil.isEmpty(queues)) {
            return;
        }

        //获取待释放的队列、从任务队列表移除、并通知充电桩改为空闲状态
        List<ChargerQueue> chargerQueueList = queues.stream().filter(queue -> queue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_END.getType())).collect(Collectors.toList());

        for (ChargerQueue queue : chargerQueueList) {
            queueService.removeById(queue.getId());
            log.info("移除充电任务 [ {} ] 成功", queue.getId());
            //充电任务结束、还原充电桩的状态为 【空闲】
            if (!chargerService.updateChargerStatus(queue.getChargerId(), ChargingStateTypeEnum.IDLE.getStateType())) {
                log.info("充电桩：[ {} ]、充电结束还原空闲状态异常", queue.getChargerId());
            }
        }

        int maxEqThreshold = strategy.getMaxEqThreshold();//最大阈值上限

        int maxTimeThreshold = strategy.getMaxTimeThreshold();//最大充电市场/分钟

        //执行充电的任务队列
        List<ChargerQueue> chargingTaskList = queues.stream().filter(queue -> queue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_START.getType())).collect(Collectors.toList());

        if (CollUtil.isEmpty(chargingTaskList)) {
            return;
        }

        for (ChargerQueue queue : chargingTaskList) {
            if (queue.getStartTime() == null) {
                continue;
            }
            //当前充电任务执行时间/分钟
            long taskTime = DateUtil.between(queue.getStartTime(), DateUtil.date(), DateUnit.MINUTE);

            String chargerId = queue.getChargerId();

            String vehicleId = queue.getVehicleId();

            //充电桩信息
            Charger charger = chargerService.getByChargerId(chargerId);

            //车辆反馈信息
            VehicleCurrent current = vehicleCurrentService.getById(vehicleId);

            if (charger == null || current == null) {
                log.error("小车编号为 [ {} ] , 获取充电桩信息或车辆反馈信息异常", vehicleId);
                continue;
            }

            log.info("小车编号为[ {} ,充电桩编号为 {},实时电量为 {},充电时间为 {}/分钟 ]", queue.getVehicleId(), queue.getChargerId(), queue.getKwh(), taskTime);
            if (queue.getKwh() >= maxEqThreshold || taskTime >= maxTimeThreshold) {

                try {
                    chargeComplete(queue, charger, current);
                } catch (Exception e) {
                    log.error("发送充电指令异常", e.getMessage());
                }
            }
        }
    }


    /**
     * 发送充电任务
     *
     * @param vehicleId
     * @param chargerId
     * @return
     */
    private boolean sendChargeTask(String vehicleId, String chargerId, String deviceType) {
        Charger charger = chargerService.getByChargerId(chargerId);
        if (charger.getPointId() == null) {
            return false;
        }
        Long pointId = charger.getPointId();
        PointDO pointDO = pointService.getById(pointId);
        Long mapId = pointDO.getMapId();
        if (mapId == null) {
            log.info("sendChargerTask method get mapId is null");
            return false;
        }
        if (StrUtil.isBlank(charger.getOrientation())) {
            log.error("充电桩充电方向 is null");
        }
        //创建充电任务
        ChargeTaskReceiveDto chargeTaskReceiveDto = ChargeTaskReceiveDto.builder().vehicleId(vehicleId).mapId(mapId).destination(pointId).deviceType(deviceType).build();

        TaskDO chargeTask;
        try {
            chargeTask = taskService.createChargeTask(chargeTaskReceiveDto);
        } catch (Exception e) {
            return false;
        }
        if (chargeTask == null) {
            log.error("sendChargerTask method create chargeTask err");
            return false;
        }
        return true;
    }


    ///**
    // * 启动充电任务
    // */
    //private void startCharging() {
    //    //查询所有空闲并启用的充电桩
    //    Queue<String> idleCharger = chargerService.getIdleCharger();
    //
    //    if (idleCharger == null || idleCharger.isEmpty()) {
    //        log.error("当前没有空闲充电桩！");
    //        return;
    //    }
    //
    //    log.info("当前空闲充电桩编号: [ {} ]", idleCharger);
    //
    //    //队列中待充电状态、没绑定充电桩的车辆
    //    List<ChargerQueue> queueList = queueService.getAwaitChargeVehicle();
    //
    //    for (ChargerQueue chargerQueue : queueList) {
    //        if (idleCharger.isEmpty()) {
    //            break;
    //        }
    //        String vehicleId = chargerQueue.getVehicleId();
    //
    //        String chargerId = idleCharger.poll();
    //
    //        //查询车辆当前实时状态、如果当前车辆不是空闲或者待充电的状态、直接执行下一个车辆充电任务
    //        VehicleCurrent vehicleCurrent = vehicleCurrentService.getById(vehicleId);
    //
    //        if (ObjectUtil.isEmpty(vehicleCurrent)) {
    //            log.error("发送充电指令时、查询车辆[ {} ]当前的信息为 null", vehicleId);
    //            continue;
    //        }
    //
    //        if ((VehicleStateInfo.IDLE.equals(vehicleCurrent.getState()) || VehicleStateInfo.NEED_CHARGING.equals(vehicleCurrent.getState()))) {
    //            if (!queueService.updateChargerId(chargerQueue.getId(), chargerId)) {
    //                log.debug("充电队列 {} 绑定充电桩异常", chargerQueue.getId());
    //                continue;
    //            }
    //
    //            log.info("充电队列绑定充电桩 [ {} ] 成功", chargerId);
    //
    //            if (!notificationChargingPileChangeStatus(vehicleId, chargerId, "03")) {
    //                log.debug("充电桩编号为 {} 修改状态为待充电状态异常", vehicleId);
    //                continue;
    //            }
    //
    //            log.info("修改数据库中改充电桩的状态属性，由01(空闲)变为03(等待接入),充电桩编号 [ {} ]", chargerId);
    //
    //            //小车发送充电主任务
    //            boolean result = sendChargeTask(vehicleId, chargerId, chargerQueue.getDeviceType());
    //
    //            if (!result) {
    //                //1、恢复充电桩状态为空闲、2、还原充电队列中的充电桩编号为 null
    //                log.error("车辆 [ {} ] 发送充电任务失败、 恢复充电桩状态为空闲、充电桩编号 [ {} ] 、还原充电队列的充电编号为 null", vehicleId, chargerId);
    //
    //                if (!notificationChargingPileChangeStatus(vehicleId, chargerId, "01")) {
    //                    log.error("充电桩编号：[ {} ] 恢复充电桩状态为空闲异常", chargerId);
    //                }
    //
    //                if (!queueService.updateChargerId(chargerQueue.getId(), null)) {
    //                    log.error("充电队列：[ {} ] 恢复充电桩编号为 null", chargerQueue.getId());
    //                }
    //            }
    //            log.info("小车编号为 {} 分配充电任务成功,充电桩编号 {}", vehicleId, chargerId);
    //        } else {
    //            log.error("车辆[ {} ] 不是【空闲】【待充电的状态】、暂不充电", vehicleId);
    //        }
    //    }
    //
    //}

    //@Override
    //public void chargingDone(ChargerStrategy strategy) {
    //    //获取待释放的队列、从任务队列表移除、并通知充电桩改为空闲状态
    //    List<ChargerQueue> queues = queueService.list();
    //    if (CollUtil.isEmpty(queues)) {
    //        return;
    //    }
    //    List<ChargerQueue> chargerQueueList = queueService.list().stream().filter(queue -> queue.getTaskStatus() == 2).collect(Collectors.toList());
    //
    //    for (ChargerQueue queue : chargerQueueList) {
    //        queueService.removeById(queue.getId());
    //        log.info("移除充电任务 [ {} ] 成功", queue.getId());
    //        //充电任务结束、还原充电桩的状态为 【空闲】
    //        if (!chargerService.updateChargerStatus(queue.getChargerId(), "01")) {
    //            log.info("chargerId：{},change idle err", queue.getChargerId());
    //        }
    //    }
    //
    //    int maxEqThreshold = strategy.getMaxEqThreshold();//最大阈值上限
    //
    //    int maxTimeThreshold = strategy.getMaxTimeThreshold();//最大充电市场/分钟
    //
    //    //执行充电的任务队列
    //    List<ChargerQueue> list = queueService.getChargingList();
    //
    //    if (list == null) {
    //        return;
    //    }
    //
    //    for (ChargerQueue queue : list) {
    //        if (queue.getStartTime() == null) {
    //            continue;
    //        }
    //        //当前充电任务执行时间/分钟
    //        long taskTime = DateUtil.between(queue.getStartTime(), DateUtil.date(), DateUnit.MINUTE);
    //
    //        String chargerId = queue.getChargerId();
    //
    //        String vehicleId = queue.getVehicleId();
    //
    //        //充电桩信息
    //        Charger charger = chargerService.getByChargerId(chargerId);
    //
    //        //车辆反馈信息
    //        VehicleCurrent current = vehicleCurrentService.getById(vehicleId);
    //
    //        if (charger == null || current == null) {
    //            log.error("小车编号为 {} , 获取充电桩信息或车辆反馈信息异常", vehicleId);
    //            continue;
    //        }
    //
    //        log.info("小车编号为[ {} ,充电桩编号为 {},实时电量为 {},充电时间为 {}/分钟 ]", queue.getVehicleId(), queue.getChargerId(), queue.getKwh(), taskTime);
    //
    //        if (queue.getKwh() >= maxEqThreshold || taskTime >= maxTimeThreshold) {
    //
    //            chargeComplete(queue, charger, current);
    //        }
    //
    //    }
    //}


    /**
     * 结束充电
     *
     * @param queue      队列
     * @param charger 充电器
     * @param current    车辆实时信息
     */
    private void chargeComplete(ChargerQueue queue, Charger charger, VehicleCurrent current) {
        String vehicleId = queue.getVehicleId();
        Long chargerIdPointId = charger.getPointId();
        if (isSendStopChargeTask(current, charger)) {
            if (sendStopChargeTask(queue, chargerIdPointId)) {
                //将队列修改为待移除状态、下次定时任务：释放充电桩、删除任务队列
                boolean updateResult = queueService.updateByVehicleIdStatus(vehicleId, ChargingQueueEnum.CHARGING_QUEUE_END.getType());
                log.info("停止充电指令已经发送、更新充电队列为【待移除】状态结果：[ {} ]", updateResult);
            }
        }
    }

    /**
     * 车辆在充电桩停止充电
     *
     * @param current
     * @return
     */
    private boolean isSendStopChargeTask(VehicleCurrent current, Charger charger) {
        PointDO pointDO = pointService.getPointWithinUncertainty(current.getX(), current.getY());
        log.info("是否发送离开充电桩指令,坐标信息： [ {} ] 、充电桩信息 [ {} ] ", pointDO, charger);
        //找不到坐标说明小车在移动中
        if (pointDO == null) {
            return false;
        }
        return charger.getPointId().equals(pointDO.getId());
    }

    /**
     * 发送停止充电任务
     *
     * @param queue 队列
     * @return boolean
     */
    public boolean sendStopChargeTask(ChargerQueue queue, Long chargerIdPointId) {
        PointDO restPoint = pointService.getRestPoint(chargerIdPointId);
        StopChargeTaskReceiveDto receiveDto = StopChargeTaskReceiveDto.builder().vehicleId(queue.getVehicleId()).mapId(restPoint.getMapId()).destination(restPoint.getId()).deviceType(queue.getDeviceType()).build();
        //发送停止充电任务
        TaskDO stopChargeTask = taskService.createStopChargeTask(receiveDto);
        return ObjectUtil.isNotNull(stopChargeTask);
    }
}
