package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.common.VehicleMsgFactory;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.common.lock.LockUtil;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.netty.reply.*;
import com.pinai.rcs.repository.AmrEnclosureRepository;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.netty.service.*;
import io.netty.channel.ChannelFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@Slf4j
@DeviceTypeAnnotation(DeviceTypeEnum.AMR)
public class ReceiveAmrMessageServiceImpl implements VehicleNettyReceiveMsgService<VehicleMsgBean> {
    /**
     * 车辆状态缓存服务
     */
    @Autowired
    private VehicleStateCacheService vehicleStateCacheService;

    /**
     * 车辆消息缓存服务
     */
    @Autowired
    private VehicleMsgCacheService vehicleMsgCacheService;

    @Autowired
    private ChargerQueueService chargerQueueService;

    @Autowired
    private ChargerService chargerService;

    /**
     * 任务服务
     */
    @Autowired
    private TaskService taskService;

    /**
     * 车辆服务
     */
    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private VehicleCurrentService VehicleCurrentService;

    @Autowired
    private VehicleCreateConfigService createConfigService;

    @Autowired
    private AmrEnclosureRepository amrEnclosureRepository;

    @Autowired
    private AmrMapService amrMapService;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private VehicleAmrInstructionService amrInstructionService;

    @Autowired
    private LockUtil lockUtil;


    /**
     * 车辆收到任务但状态变为空闲确认时间
     */
    private static final int AGV_TASK_TIME_LIMIT = 5;

    /**
     * 补发时间间隔/分钟
     */
    private static final int REISSUE_INTERVAL = 2;

    /**
     * 最后重新发行时间
     */
    private Date LAST_REISSUE_TIME = null;


    @Override
    public void msgReceive(VehicleMsgBean msg, String vehicleId) {
        VehicleReturnMsgPO vehicleReturnMsgPO = vehicleStateCacheService.getConnectionInfoByChannel(vehicleId);
        switch (msg.getMsgType()) {
            case VehicleMessageType.INIT:
                VehicleAmrInitContent amrInitContent = JSONObject.parseObject(msg.getContent(), VehicleAmrInitContent.class);
                //是否已经创建车辆
                Vehicle vehicle = vehicleService.getVehicleInfo(amrInitContent.getAmrId());
                if (ObjectUtil.isEmpty(vehicle)) {
                    log.error("AMR INIT error、VehicleInfo is null");
                    return;
                }
                vehicleReturnMsgPO.setVehicleId(vehicle.getVehicleId());
                vehicleReturnMsgPO.setDeviceType(vehicle.getDeviceType());
                vehicleReturnMsgPO.setReissueCount(0);
                // handlerAdded()保存channel时、主键为随机生成、初始化信息绑定当前agvId:vehicleId随机生成的UUID
                vehicleStateCacheService.removeVehicleConnectionInfo(vehicleId);
                //创建发送、接受线程 、车辆队列
                createConfigService.createConfigService(vehicle);

                VehicleMsgBean msgBean = VehicleMsgFactory.newAmrInitRespMessage();

                AmrMap enableMap = amrMapService.getEnableMap();

                if (ObjectUtil.isNotEmpty(enableMap)) {
                    List<AmrEnclosure> amrEnclosureList = amrEnclosureRepository.getEnclosureListByMapId(enableMap.getId());
                    String biddenArea = getBiddenArea(amrEnclosureList);
                    VehicleAmrInitReply initReply = VehicleAmrInitReply.builder().mapName(enableMap.getName()).forbiddenArea(biddenArea).build();
                    msgBean.setContent(JSONObject.toJSONString(initReply));
                }

                vehicleReturnMsgPO.getChannel().writeAndFlush(msgBean).addListener((ChannelFuture writeFuture) -> {
                    if (writeFuture.isSuccess()) {
                        log.info("车辆 [ {} ]-[ {} ] 发送初始化指令：[ {} ]", vehicle.getDeviceType(), vehicle.getVehicleId(), msgBean);
                        //绑定当前init vehicle 的 agvId
                        String ip = String.valueOf(vehicleReturnMsgPO.getChannel().remoteAddress());
                        vehicleStateCacheService.setVehicleConnectionInfo(vehicleReturnMsgPO);
                        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleReturnMsgPO.getVehicleId());
                        if (vehicleTask == null) {
                            vehicleService.initUpdateVehicle(vehicleReturnMsgPO.getVehicleId(), ip, VehicleStateInfo.IDLE, VehicleEnableStateType.START);
                        } else {
                            vehicleService.updateEnableVehicleState(vehicleReturnMsgPO.getVehicleId(), VehicleEnableStateType.START);
                        }
                    } else {
                        log.error("车辆 [ {} ]-[ {} ] 发送失败", vehicle.getDeviceType(), vehicle.getVehicleId());
                    }
                });
                break;
            case VehicleMessageType.DATA:
                if (StrUtil.isEmpty(msg.getPath()) || StrUtil.isEmpty(msg.getContent())) {
                    log.error("车辆 [ {} ]-[ {} ]、Path or MessageContent is null", vehicleId, vehicleReturnMsgPO.getDeviceType());
                }
                switch (msg.getPath()) {
                    case VehicleMessagePath.DRIVEUNIT_OPERATION_RESULT:
                        operationResultManage(msg.getContent(), vehicleId);
                        break;
                    case VehicleMessagePath.DRIVEUNIT_FRAME:
                        lockUtil.executeWithLock(vehicleId, () -> {
                            heartRateFeedbackManage(msg.getContent(), vehicleId);
                            return Boolean.TRUE;
                        });
                        break;
                    case VehicleMessagePath.DRIVEUNIT_CHARGER:
                        TimeInterval timer = DateUtil.timer();
                        log.info("AMR主动充电开始");
                        //amr操作页面发起创建充电任务的指令
                        Vehicle vehicleInfo = vehicleService.getVehicleInfo(vehicleId);
                        VehicleCurrent vehicleCurrent = VehicleCurrentService.getVehicleCurrentInfo(vehicleId);
                        if (ObjectUtil.isEmpty(vehicleInfo) || ObjectUtil.isEmpty(vehicleCurrent)) {
                            sendChargingReceive(vehicleReturnMsgPO, VehicleResponseCode.VEHICLE_NOT_EXIST.getMessage());
                            return;
                        }
                        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);
                        if (ObjectUtil.isNotNull(vehicleTask) && vehicleTask.getGeneralType().equals(VehicleOperationCode.CHARGE) && vehicleCurrent.getState().equals(VehicleStateInfo.ERROR)) {
                            boolean chargeResult = amrInstructionService.charge(vehicleId, vehicleTask.getTheta(), vehicleTask.getTargetX(), vehicleTask.getTargetY());
                            log.info("车辆[ {} ]充电异常处理、补发充电指令结果：[{} ]", vehicleId, chargeResult);
                        }
                        String result = chargerQueueService.checkCreateChargingQueue(vehicleInfo);
                        if (result.equals(VehicleResponseCode.VEHICLE_CHECK_CHARGING_SUCCESS.getMessage())) {
                            if (chargerQueueService.createChargingQueue(vehicleCurrent)) {
                                sendChargingReceive(vehicleReturnMsgPO, VehicleResponseCode.VEHICLE_CHECK_CHARGING_SUCCESS.getMessage());
                            } else {
                                sendChargingReceive(vehicleReturnMsgPO, VehicleResponseCode.VEHICLE_CHARGE_TASK_QUEUE_ERROR.getMessage());
                            }
                        } else {
                            sendChargingReceive(vehicleReturnMsgPO, result);
                        }
                        log.info("AMR主动充电结束,毫秒数:[{}],花费时间:[{}],分钟数:[{}]", timer.interval(), timer.intervalRestart(), timer.intervalMinute());
                        break;
                    default:
                        break;
                }
                break;
            default:
                break;
        }
    }

    private void sendChargingReceive(VehicleReturnMsgPO vehicleReturnMsgPO, String result) {
        log.info("AMR:[{}] 主动发送充电指令、结果", vehicleReturnMsgPO.getVehicleId(), result);
        VehicleMsgBean checkChargingMsgBean = VehicleMsgFactory.newAmrCheckChargingMessage(result);
        vehicleReturnMsgPO.getChannel().writeAndFlush(checkChargingMsgBean).addListener((ChannelFuture writeFuture) -> {
            if (writeFuture.isSuccess()) {
                log.info("AMR [{}] 主动创建充电任务结果：[{}]", vehicleReturnMsgPO.getVehicleId(), result);
            }
        });
    }

    /**
     * 获得栅栏区域
     *
     * @param amrEnclosureList amr附件列表
     * @return {@link String}
     */
    private String getBiddenArea(List<AmrEnclosure> amrEnclosureList) {
        StringBuilder builder = new StringBuilder();
        for (AmrEnclosure amrEnclosure : amrEnclosureList) {
            String points = amrEnclosure.getPoints();
            JSONArray jsonArray = JSONArray.parseArray(points);
            List<Coordinate> coordinateList = jsonArray.toJavaList(Coordinate.class);
            if (CollUtil.isNotEmpty(coordinateList)) {
                for (Coordinate coordinate : coordinateList) {
                    builder.append(coordinate.getX()).append(",").append(coordinate.getY()).append("|");
                }
                builder.append(";");
            }
        }
        return builder.toString();
    }

    /**
     * 操作结果管理
     *
     * @param content   内容
     * @param vehicleId 车辆标识
     */
    private void operationResultManage(String content, String vehicleId) {
        VehicleAmrOperationFeedback operationFeedback = JSONObject.parseObject(content, VehicleAmrOperationFeedback.class);
        String instructionState = operationFeedback.getInstructionState();
        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);
        if (ObjectUtil.isEmpty(vehicleTask)) {
            log.error("AMR 指令反馈处理:[ {} ],任务为空！", operationFeedback);
            return;
        }
        log.info("AMR 车辆 [ {} ] 指令反馈:[ {} ],任务：[ {} ]", vehicleId, operationFeedback, vehicleTask);
        switch (instructionState) {
            case VehicleOperationResult.COMPLETED:
                checkVehicleAmrTask(vehicleId, operationFeedback.getOperationCode(), vehicleTask);
                break;
            case VehicleOperationResult.SEND:
                //如果车辆任务是【发送状态】是否设置补发场景
                break;
            case VehicleOperationResult.EXECUTION:
            case VehicleOperationResult.RECEIVE:
                vehicleTask.setTaskState(instructionState);
                vehicleMsgCacheService.saveVehicleTask(vehicleTask, vehicleId);
                break;
            case VehicleOperationResult.EXCEPTION:
                //TODO:车辆反馈任务的异常场景处理
                String errorMsg = operationFeedback.getErrorMsg();
                vehicleTask.setTaskState(VehicleOperationResult.EXECUTION);
                vehicleMsgCacheService.saveVehicleTask(vehicleTask, vehicleId);
                log.error("车辆[ {} ]任务异常 [ {} ]、处理是否重发指令", vehicleId, errorMsg);
                break;
            default:
                break;
        }
    }

    /**
     * 检查车辆amr任务
     *
     * @param vehicleId     车辆标识
     * @param operationCode 操作码
     * @param vehicleTask   车辆任务
     */
    private void checkVehicleAmrTask(String vehicleId, String operationCode, VehicleSubTaskPO vehicleTask) {
        VehicleCurrent vehicleCurrent = vehicleMsgCacheService.getVehicleCurrent(vehicleId);
        switch (operationCode) {
            case VehicleOperationCode.MOVE:
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.CHARGE:
                ChargerQueue chargeQueue = chargerQueueService.getChargeQueue(vehicleId);
                //修改充电队列开始时间
                if (chargeQueue != null) {
                    chargerQueueService.queueStartCharge(chargeQueue.getVehicleId());
                    //将充电桩修改为【充电中】状态
                    chargerService.updateChargerStatus(chargeQueue.getChargerId(), ChargingStateTypeEnum.WORKING.getStateType());
                }
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.STOP_CHARGE:
                //修改充电结束时间
                ChargerQueue queue = chargerQueueService.getChargeQueue(vehicleId);
                if (queue != null) {
                    chargerQueueService.queueStopCharge(queue.getId());
                }
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.PAUSE:
                //保存车辆暂停标记、不能移除任务
                vehicleMsgCacheService.setVehiclePauseMsg(vehicleId, DateUtil.now());
                break;
            case VehicleOperationCode.RECOVER:
                //清除车辆暂停标记
                vehicleMsgCacheService.delVehiclePauseMsg(vehicleId);
                break;
            case VehicleOperationCode.AMR_INITIAL_POSE:
            default:
                break;
        }
    }

    /**
     * 心率反馈管理
     *
     * @param content   内容
     * @param vehicleId 车辆标识
     */
    private void heartRateFeedbackManage(String content, String vehicleId) {
        VehicleAmrHeartRateFeedback heartRateFeedback = JSONObject.parseObject(content, VehicleAmrHeartRateFeedback.class);
        //log.info("Amr 心跳信息:[ {} ]", heartRateFeedback);
        VehicleCurrent current = transitionVehicleCurrent(vehicleId, heartRateFeedback);
        VehicleCurrentService.setVehicleCurrentInfo(current);
        //发布通知地图车辆实时信息的事件
        eventProducer.post(IdentifierConstant.VEHICLE_HEARTBEAT, current);
        //当前车辆是否有任务
        VehicleSubTaskPO subtaskPO = vehicleMsgCacheService.getVehicleTask(vehicleId);
        if (ObjectUtil.isNull(subtaskPO)) {
            return;
        }
        if (!(subtaskPO.getTaskState().equals(VehicleOperationResult.RECEIVE) || subtaskPO.getTaskState().equals(VehicleOperationResult.EXECUTION))) {
            return;
        }
        //任务超时后补发
        long timedDiff = DateUtil.between(DateUtil.parse(subtaskPO.getStartTime()), DateUtil.date(), DateUnit.MINUTE);
        if (timedDiff < AGV_TASK_TIME_LIMIT) {
            return;
        }
        //补发时间间隔
        if (LAST_REISSUE_TIME != null && DateUtil.between(LAST_REISSUE_TIME, DateUtil.date(), DateUnit.MINUTE) < REISSUE_INTERVAL) {
            return;
        }
        LAST_REISSUE_TIME = DateUtil.date();
        if (current.getState().equals(VehicleStateInfo.IDLE) || current.getState().equals(VehicleStateInfo.ERROR)) {
            switch (subtaskPO.getGeneralType()) {
                case VehicleOperationCode.MOVE:
                    amrInstructionService.taskMove(vehicleId, subtaskPO.getTheta(), subtaskPO.getX(), subtaskPO.getY(), subtaskPO.getAmrPointName(), subtaskPO.getAmrCommodityDtoList());
                    break;
                case VehicleOperationCode.CHARGE:
                    amrInstructionService.charge(vehicleId, subtaskPO.getTheta(), subtaskPO.getX(), subtaskPO.getTargetY());
                    break;
                case VehicleOperationCode.STOP_CHARGE:
                    amrInstructionService.stopCharge(vehicleId, subtaskPO.getTheta(), subtaskPO.getX(), subtaskPO.getTargetY());
                    break;
                default:
                    break;
            }
        }
    }

    private VehicleCurrent transitionVehicleCurrent(String vehicleId, VehicleAmrHeartRateFeedback heartbeatFeedback) {

        VehicleCurrent vehicleCurrent = vehicleMsgCacheService.getVehicleCurrent(vehicleId);

        if (vehicleCurrent == null) {
            vehicleCurrent = new VehicleCurrent();
            vehicleCurrent.setVehicleId(vehicleId);
            vehicleCurrent.setErrorState(0);
            vehicleCurrent.setDeviceType(DeviceTypeEnum.AMR.getDeviceType());
        }

        vehicleCurrent.setFinallyHeartbeatTime(DateUtil.now());
        vehicleCurrent.setHeartbeatCount(heartbeatFeedback.getHeartbeatCount());
        vehicleCurrent.setX(heartbeatFeedback.getX());
        vehicleCurrent.setY(heartbeatFeedback.getY());
        vehicleCurrent.setEnergyLevel(heartbeatFeedback.getBatteryLevel());
        vehicleCurrent.setPowerPressure(heartbeatFeedback.getPowerPressure());
        vehicleCurrent.setTemperature(heartbeatFeedback.getTemperature());


        VehicleSubTaskPO subtaskPO = vehicleMsgCacheService.getVehicleTask(vehicleId);

        //车体朝向
        vehicleCurrent.setAngle(heartbeatFeedback.getTheta());
        //速度
        vehicleCurrent.setVelocity(heartbeatFeedback.getSpeed());

        int robotState = heartbeatFeedback.getRobotState();

        switch (robotState) {
            case 0:
            case 6:
                vehicleCurrent.setState(VehicleStateInfo.IDLE);
                break;
            case 1:
                if (subtaskPO == null) {
                    vehicleCurrent.setState(VehicleStateInfo.IDLE);
                } else {
                    if (StrUtil.isBlank(subtaskPO.getTaskState())) {
                        vehicleCurrent.setState(VehicleStateInfo.IDLE);
                    } else {
                        vehicleCurrent.setState(VehicleStateInfo.EXECUTING);
                    }
                }
                break;
            case 2:
                vehicleCurrent.setState(VehicleStateInfo.CHARGING);
                break;
            case 3:
            case 5:
                vehicleCurrent.setState(VehicleStateInfo.ERROR);
                break;
            case 4:
                vehicleCurrent.setState(VehicleStateInfo.PAUSE);
                break;
            default:
                log.error("vehicle id is {},receive error state {}", vehicleId, robotState);
                vehicleCurrent.setState(VehicleStateInfo.ERROR);
                break;
        }
        if (4 != robotState) {
            vehicleCurrent.setStateErrorTime(null);
        }
        vehicleCurrent.setRobotState(String.valueOf(robotState));

        // 车辆充电状态时、更新充队列的电量
        if (vehicleCurrent.getState().equals(VehicleStateInfo.CHARGING)) {
            //修改充电任务的电量
            ChargerQueue queue = chargerQueueService.getChargeQueue(vehicleId);
            if (queue != null) {
                int kwh = Double.valueOf(heartbeatFeedback.getBatteryLevel()).intValue();
                chargerQueueService.updateChargerQueueKwh(queue.getId(), kwh);
            }
        }
        //判断是否暂停
        String time = vehicleMsgCacheService.getVehiclePauseMsg(vehicleId);
        if (StrUtil.isNotBlank(time) && !VehicleOperationCode.CHARGE.equals(vehicleCurrent.getState())) {
            vehicleCurrent.setState(VehicleStateInfo.PAUSE);
        }
        String errorCode = heartbeatFeedback.getErrorCode();
        vehicleCurrent.setErrorCode(errorCode);
        return vehicleCurrent;
    }
}
