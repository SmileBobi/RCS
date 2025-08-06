package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.common.VehicleMsgFactory;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.common.lock.LockUtil;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.netty.reply.*;
import com.pinai.rcs.repository.PointRepository;
import com.pinai.rcs.repository.WarehouseMapRepository;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.netty.service.*;
import io.netty.channel.ChannelFuture;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@DeviceTypeAnnotation(DeviceTypeEnum.AGV)
public class ReceiveAgvMessageServiceImpl implements VehicleNettyReceiveMsgService<VehicleMsgBean> {
    @Value("${rcs.simulate}")
    private boolean simulate;
    /**
     * 车辆状态缓存服务
     */
    @Autowired
    private VehicleStateCacheService vehicleStateCacheService;

    /**
     * 车辆相关管理服务
     */
    @Autowired
    private VehicleCorrelationManageService vehicleCorrelationManageService;

    /**
     * 车辆服务
     */
    @Autowired
    private VehicleService vehicleService;

    /**
     * 车辆消息缓存服务
     */
    @Autowired
    private VehicleMsgCacheService vehicleMsgCacheService;

    /**
     * 当前的服务
     */
    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Autowired
    private ChargerService chargerService;

    /**
     * 点服务
     */
    @Autowired
    private PointService pointService;

    @Autowired
    private VehicleCreateConfigService createConfigService;

    @Autowired
    private VehicleOperationService operationService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ChargerQueueService chargerQueueService;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private PointRepository pointRepository;

    @Autowired
    private WarehouseMapRepository warehouseMapRepository;

    @Autowired
    private LockUtil lockUtil;

    /**
     * agv补发次数上限
     */
    private static final int AGV_WORK_AROUNND_NUM_LIMIT = 20;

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
                VehicleInitContent initContent = JSONObject.parseObject(msg.getContent(), VehicleInitContent.class);
                //是否已经创建车辆
                Vehicle vehicle = vehicleService.getVehicleInfo(initContent.getAgvId());
                if (vehicle != null) {
                    vehicleReturnMsgPO.setVehicleId(vehicle.getVehicleId());
                    vehicleReturnMsgPO.setDeviceType(vehicle.getDeviceType());
                    vehicleReturnMsgPO.setReissueCount(0);
                    // handlerAdded()保存channel时、主键为随机生成、初始化信息绑定当前agvId:vehicleId随机生成的UUID
                    vehicleStateCacheService.removeVehicleConnectionInfo(vehicleId);
                    log.info("创建小车：{}发送、接受线程 、车辆队列",vehicleId);
                    createConfigService.createConfigService(vehicle);

                    boolean result = vehicleCorrelationManageService.checkVehicleShelf(vehicle.getVehicleId());

                    if (!result) {
                        log.error("vehicle init shelf false,vehicle id:", vehicle.getVehicleId());
                        return;
                    }

                } else {
                    log.error("vehicle init error vehicleInfo is null");
                    return;
                }

                VehicleMsgBean msgBean = VehicleMsgFactory.newAgvInitRespMessage();
                String qrCodePointInfo=null;
                if(simulate){
                    //AGV
                    qrCodePointInfo = qrCodePointInfo(initContent);
                }else{
                    //模拟
                    qrCodePointInfo = queryQrCode(initContent);
                }
                msgBean.setContent(qrCodePointInfo);
                vehicleReturnMsgPO.getChannel().writeAndFlush(msgBean).addListener((ChannelFuture writeFuture) -> {
                    if (writeFuture.isSuccess()) {
                        log.info("接收到的初始化指令：[ {} ]", initContent);
                        log.info("发送初始化指令：[ {} ]", msgBean);
                        //绑定当前init vehicle 的 agvId
                        String ip = String.valueOf(vehicleReturnMsgPO.getChannel().remoteAddress());
                        vehicleStateCacheService.setVehicleConnectionInfo(vehicleReturnMsgPO);
                        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleReturnMsgPO.getVehicleId());
                        if (vehicleTask == null) {
                            vehicleService.initUpdateVehicle(vehicleReturnMsgPO.getVehicleId(), ip, VehicleStateInfo.IDLE, VehicleEnableStateType.START);
                        } else {
                            //修改车辆状态为启用
                            vehicleService.updateEnableVehicleState(vehicleReturnMsgPO.getVehicleId(), VehicleEnableStateType.START);
                        }
                    } else {
                        log.error("发送失败");
                    }
                });
                break;
            case VehicleMessageType.DATA:
                if (msg.getPath() == null) {
                    log.error("AgvMsgBean path is null");
                    return;
                }
                String path = msg.getPath();
                switch (path) {
                    case VehicleMessagePath.DRIVEUNIT_OPERATION_RESULT:
                        operationResultManage(msg, vehicleId);
                        break;
                    case VehicleMessagePath.DRIVEUNIT_FRAME:
                        lockUtil.executeWithLock(vehicleId, () -> {
                            heartRateFeedbackManage(msg, vehicleId);
                            return Boolean.TRUE;
                        });
                        break;
                    default:
                        break;
                }
                break;
            default:
                break;
        }
    }


    /**
     * 指令反馈结果管理
     *
     * @param msg       消息
     * @param vehicleId 车辆标识
     */
    private void operationResultManage(VehicleMsgBean msg, String vehicleId) {
        VehicleOperationFeedback operationFeedback = JSONObject.parseObject(msg.getContent(), VehicleOperationFeedback.class);
        String resultCode = operationFeedback.getResult();
        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);
        log.info("车辆子任务信息:{}",vehicleTask);
        if (vehicleTask == null) {
            log.error("AGV 指令反馈处理:[ {} ],任务为空！", operationFeedback);
            return;
        }
       /* if (!VehicleOperationCode.MOVE.equals(operationFeedback.getOperationCode())) {
            log.debug("AGV 指令反馈信息处理：[{}],任务信息: [{}] ", operationFeedback, vehicleTask);
        }*/
        if (!vehicleTask.getOperationId().equals(operationFeedback.getOperationId())) {
            log.debug("AGV 任务ID不一致：指令反馈信息[{}],缓存任务信息: [{}] ", operationFeedback, vehicleTask);
            if(!vehicleTask.getGeneralType().equals(operationFeedback.getOperationCode())){
                log.debug("AGV 任务指令不一致");
                return;
            }
        }
        switch (resultCode) {
            case VehicleOperationResult.COMPLETED:
                    checkVehicleTask(vehicleId, operationFeedback.getOperationCode());
                break;
            case VehicleOperationResult.RECEIVE:
            case VehicleOperationResult.EXECUTION:
            case VehicleOperationResult.EXCEPTION:
                vehicleTask.setTaskState(resultCode);
                vehicleMsgCacheService.saveVehicleTask(vehicleTask, vehicleId);
                log.info("{}任务保存到缓存cacheManager:{}",vehicleId,vehicleTask);
                break;
            default:
                log.error("vehicle：{} operation exception,resultCode is {}", vehicleId, operationFeedback.getOperationCode());
                break;
        }
    }


    /**
     * 心跳反馈管理
     *
     * @param msg
     * @param vehicleId 车辆标识
     */
    private void heartRateFeedbackManage(VehicleMsgBean msg, String vehicleId) {
        VehicleHeartbeatFeedback heartbeatFeedback = JSONObject.parseObject(msg.getContent(), VehicleHeartbeatFeedback.class);

        //TODO:模拟车辆必须要有坐标点、对接AGV时不需要
        if (0 == heartbeatFeedback.getY() && 0 == heartbeatFeedback.getX()) {
            log.error("车辆：[ {} ] 位置异常 心跳反馈：[ {} ]", vehicleId, heartbeatFeedback);
            return;
        }
//        log.info("心跳：[ {} ]", heartbeatFeedback);
        //当前实时信息
        VehicleCurrent vehicleCurrent = transitionVehicleCurrent(vehicleId, heartbeatFeedback);
        vehicleCurrent.setDeviceType(DeviceTypeEnum.AGV.getDeviceType());
        vehicleCurrentService.setVehicleCurrentInfo(vehicleCurrent);

        //发布通知地图车辆实时信息的事件
        eventProducer.post(IdentifierConstant.VEHICLE_HEARTBEAT, vehicleCurrent);

        //车辆异常
        if (VehicleStateInfo.ERROR.equals(vehicleCurrent.getState())) {
            return;
        }

        byte robotState = heartbeatFeedback.getRobotState();

        VehicleSubTaskPO subtaskPO = vehicleMsgCacheService.getVehicleTask(vehicleId);

        //没有缓存任务
        if (ObjectUtil.isEmpty(subtaskPO)) {
            return;
        }
        //指令不补发、不主动完成任务。补发=》任务状态：已收到、 主动完成任务=》任务状态：执行中
        if (!(VehicleOperationResult.RECEIVE.equals(subtaskPO.getTaskState())
                || VehicleOperationResult.EXECUTION.equals(subtaskPO.getTaskState())
                || VehicleOperationResult.SEND.equals(subtaskPO.getTaskState()))) {
            return;
        }

        if (ObjectUtil.isNull(subtaskPO.getStartTime())) {
            return;
        }
        //任务未超时不补发
        long timedDiff = DateUtil.between(DateUtil.parse(subtaskPO.getStartTime()), DateUtil.date(), DateUnit.MINUTE);
        if (timedDiff < AGV_TASK_TIME_LIMIT) {
            return;
        }


        //小于补发时间间隔，不补发
        if (LAST_REISSUE_TIME != null && DateUtil.between(LAST_REISSUE_TIME, DateUtil.date(), DateUnit.MINUTE) < REISSUE_INTERVAL) {
            return;
        }
        LAST_REISSUE_TIME = DateUtil.date();
        log.error("车辆 [ {} ] 状态 [ {} ] 任务 [ {} ]", vehicleId, vehicleCurrent.getState(), subtaskPO);
        switch (robotState) {
            case 0:
                //TODO:move指令不补发、不主动完成任务。补发=》任务状态：已收到、 主动完成任务=》任务状态：执行中
                instructionReissue(vehicleCurrent, subtaskPO);
            case 1:
            case 2:
                //如果当前任务是ROUTE指令
                if (subtaskPO.getGeneralType().equals(VehicleOperationCode.ROUTE)) {
                    if (subtaskPO.getTaskState().equals(VehicleOperationResult.SEND)) {
                        //路径未发送成功处理
                        operationService.route(subtaskPO.getSteps(), vehicleId);
                    } else if (subtaskPO.getTaskState().equals(VehicleOperationResult.RECEIVE)) {
                        PointDO pointDO = pointService.getPointWithinUncertainty(vehicleCurrent.getX(), vehicleCurrent.getY());
                        if (pointDO == null) {
                            log.error("车辆 [ {} ] 位置异常、任务 [ {} ]", vehicleId, subtaskPO);
                            return;
                        }
                        //已达到目标点
                        if (pointDO.getHouseY() == subtaskPO.getTargetY() && pointDO.getHouseX() == subtaskPO.getTargetX()) {
                            if(null != vehicleCurrent.getShelfQrcode()){
                                vehicleCorrelationManageService.updateShelfLocation(subtaskPO.getTargetX(), subtaskPO.getTargetY(), vehicleCurrent.getShelfQrcode());
                            }else{
                                log.info("无货架，无需更新货架位置信息");
                            }
                            vehicleMsgCacheService.delVehicleTask(vehicleId);
                            taskService.notifySubTaskComplete(vehicleId);
                        }
                    }
                }
                break;
            case 3:
                //车辆已经是充电状态、则主动上报任务完成、并移除任务
                if (VehicleOperationCode.CHARGE.equals(subtaskPO.getGeneralType())) {
                    //修改充电结束时间
                    ChargerQueue queue = chargerQueueService.getChargeQueue(vehicleId);
                    if (queue != null) {
                        chargerQueueService.queueStopCharge(queue.getId());
                    }
                    vehicleMsgCacheService.delVehicleTask(vehicleId);
                    taskService.notifySubTaskComplete(vehicleId);
                }
                //车辆已经发送停止充电指令、车辆仍是充电状态、补发停止充电指令
                if (VehicleOperationCode.STOP_CHARGE.equals(subtaskPO.getGeneralType())) {
                    String startTime = subtaskPO.getStartTime();
                    long betweenDay = DateUtil.between(DateUtil.parse(startTime), DateUtil.date(), DateUnit.SECOND);
                    if (betweenDay > AGV_TASK_TIME_LIMIT) {
                        if (operationService.stopCharge(vehicleId)) {
                            log.info("已发送【停止充电】指令、车辆仍是【充电】状态、重新补发停止充电指令成功。");
                        }
                    }
                }
                break;
            case 5:
                //如果当前指令是【恢复】指令、但是车辆还是 【暂停状态】 重发 恢复指令
                if (VehicleOperationCode.RECOVER.equals(subtaskPO.getGeneralType())) {
                    if (operationService.recover(vehicleId)) {
                        log.info("已发送【恢复】指令、车辆仍是【暂停】状态、重新补发恢复指令成功。");
                    }
                }
                break;
            default:
                log.info("其他车辆状态暂无处理");
                break;
        }
    }

    /**
     * 检查车辆的任务
     *
     * @param vehicleId     车辆标识
     * @param operationCode 操作码
     */
    private void checkVehicleTask(String vehicleId, String operationCode) {
        log.info("车辆任务检查");
        VehicleCurrent vehicleCurrent = vehicleMsgCacheService.getVehicleCurrent(vehicleId);
        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);
        switch (operationCode) {
            case VehicleOperationCode.ROUTE:
                PointDO pointDO = pointService.getPointWithinUncertainty(vehicleCurrent.getX(), vehicleCurrent.getY());
                log.info("路径指令反馈完成、当前坐标点的位置：[ {} ]", pointDO.toString());
                if (pointDO == null) {
                    if (5 == vehicleCurrent.getErrorState()) {
                        return;
                    }
                    vehicleService.updateVehicleStateError(vehicleId);
                    vehicleCurrent.setErrorState(5);
                    vehicleMsgCacheService.setVehicleCurrent(vehicleCurrent);
                    return;
                } else {
                    if (5 == vehicleCurrent.getErrorState()) {
                        vehicleCurrent.setErrorState(0);
                        vehicleMsgCacheService.setVehicleCurrent(vehicleCurrent);
                    }
                }
                if(StringUtils.isNotBlank(vehicleTask.getShelfQrCode())){
                    vehicleCorrelationManageService.updateShelfLocation(vehicleCurrent.getX(), vehicleCurrent.getY(), vehicleTask.getShelfQrCode());
                }
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.CHARGE:
                //修改充电队列开始时间
                ChargerQueue chargeQueue = chargerQueueService.getChargeQueue(vehicleId);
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
            case VehicleOperationCode.LIFTUP:
                if (vehicleTask.getGeneralType().equals(VehicleOperationCode.LIFTUP) && StrUtil.isNotBlank(vehicleTask.getShelfQrCode())) {
                    //更新货架状态为任务执行中
                    vehicleCorrelationManageService.updateShelfState(vehicleTask.getShelfQrCode(), "00");
                    log.info("车辆 [ {} ] 顶升任务完成、更新货架 [ {} ]", vehicleId, vehicleTask.getShelfQrCode());
                }
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.PUTWN:
                if (vehicleTask.getGeneralType().equals(VehicleOperationCode.PUTWN)) {
                    //更新货架状态
                    boolean putWnResult = vehicleCorrelationManageService.updateShelfState(vehicleTask.getShelfQrCode(), "01");
                    //更新货架位置
                    vehicleCorrelationManageService.updateShelfLocation(vehicleCurrent.getX(), vehicleCurrent.getY(), vehicleTask.getShelfQrCode());
                    log.info("车辆 [ {} ] 下降任务完成、更新货架 [ {} ] 状态：[ {} ]", vehicleId, vehicleTask.getShelfQrCode(), putWnResult);
                }
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.CHECK_TRAY:
            case VehicleOperationCode.ROTATE_TRAY:
            case VehicleOperationCode.AGV_ROTATE:
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            default:
                log.info("agv untreated: {}", operationCode);
                break;
        }
    }

    /**
     * 心跳反馈转车辆实时信息
     *
     * @param vehicleId         车辆标识
     * @param heartbeatFeedback 心跳反馈
     * @return {@link VehicleCurrent}
     */
    private VehicleCurrent transitionVehicleCurrent(String vehicleId, VehicleHeartbeatFeedback heartbeatFeedback) {

        VehicleCurrent vehicleCurrent = vehicleMsgCacheService.getVehicleCurrent(vehicleId);

        if (vehicleCurrent == null) {
            vehicleCurrent = new VehicleCurrent();
            vehicleCurrent.setVehicleId(vehicleId);
            vehicleCurrent.setErrorState(0);
        }

        vehicleCurrent.setFinallyHeartbeatTime(DateUtil.now());

        vehicleCurrent.setX(heartbeatFeedback.getX());
        vehicleCurrent.setY(heartbeatFeedback.getY());
        vehicleCurrent.setEnergyLevel(heartbeatFeedback.getPower());
        vehicleCurrent.setPowerPressure(heartbeatFeedback.getPowerPressure());
        vehicleCurrent.setTemperature(heartbeatFeedback.getTemperature());
        vehicleCurrent.setElectricCurrent(heartbeatFeedback.getElectricCurrent());


        VehicleSubTaskPO subtaskPO = vehicleMsgCacheService.getVehicleTask(vehicleId);

        if (heartbeatFeedback.getBucketState() == 1) {
            vehicleCurrent.setShelfQrcode(heartbeatFeedback.getTrayID());
        } else {
            vehicleCurrent.setShelfQrcode(null);
        }

        //车体朝向
        vehicleCurrent.setAngle(heartbeatFeedback.getHeading());
        //速度
        vehicleCurrent.setVelocity(heartbeatFeedback.getSpeed());
        //托盘高度
        vehicleCurrent.setPodHeight(heartbeatFeedback.getPodHeight());

        int robotState = heartbeatFeedback.getRobotState();

        switch (robotState) {
            case 0:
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
                vehicleCurrent.setState(VehicleStateInfo.EXECUTING);
                break;
            case 3:
                vehicleCurrent.setState(VehicleStateInfo.CHARGING);
                break;
            case 4:
                vehicleCurrent.setState(VehicleStateInfo.ERROR);
                if (vehicleCurrent.getStateErrorTime() == null) {
                    vehicleCurrent.setStateErrorTime(DateUtil.now());
                }
                break;
            case 5:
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
                //若车辆为充电状态,且当前子任务为充电任务，且已完成
                if(subtaskPO != null && AgvVehicleOperationEnum.CHARGE.getCode().equals(subtaskPO.getGeneralType()) && VehicleOperationResult.COMPLETED.equals(subtaskPO.getTaskState())){
                    //修改充电队列为充电中
                    if(!queue.getTaskStatus().equals(ChargingQueueEnum.CHARGING_QUEUE_START.getType())){
                        chargerQueueService.updateByVehicleIdStatus(vehicleId,ChargingQueueEnum.CHARGING_QUEUE_START.getType());

                    }
                    //修改充电桩为充电中
                    Charger charger = chargerService.getByChargerId(queue.getChargerId());
                    if(!ChargingStateTypeEnum.WORKING.getStateType().equals(charger.getState())){
                        chargerService.updateChargerStatus(charger.getChargerId(),ChargingStateTypeEnum.WORKING.getStateType());
                    }

                    //修改充电开始时间
                    if(queue.getStartTime() == null){
                        chargerQueueService.queueStartCharge(vehicleId);
                    }
                }

                double kwh = Double.valueOf(heartbeatFeedback.getPower());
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

        if (StrUtil.isNotBlank(errorCode) && !VehicleErrorCodeInfo.NO_ERR.equals(heartbeatFeedback.getErrorCode())) {
            if (vehicleCurrent.getErrorCodeTime() == null) {
                vehicleCurrent.setErrorCodeTime(DateUtil.now());
            }
        } else {
            vehicleCurrent.setErrorCodeTime(null);
        }

        if (vehicleCurrent.getErrorCodeTime() != null) {
            Date parse = DateUtil.parse(vehicleCurrent.getErrorCodeTime());
            long betweenDay = DateUtil.between(parse, DateUtil.date(), DateUnit.SECOND);
            if (betweenDay > 5) {
                if (2 != vehicleCurrent.getErrorState()) {
                    Vehicle vehicleInfo = vehicleMsgCacheService.getVehicleInfo(vehicleId);
                    if (vehicleInfo != null && !VehicleStateInfo.ERROR.equals(vehicleInfo.getState()) && !VehicleStateInfo.ONHOOK.equals(vehicleInfo.getState())) {
                        vehicleInfo.setState(VehicleStateInfo.ERROR);
                        vehicleService.updateVehicleState(vehicleId, VehicleStateInfo.ERROR);
                        vehicleCurrent.setErrorState(2);
                        vehicleMsgCacheService.setVehicleCurrent(vehicleCurrent);
                    }
                }
                return vehicleCurrent;
            }
        } else {
            if (2 == vehicleCurrent.getErrorState()) {
                vehicleCurrent.setErrorState(0);
                //TODO:恢复车辆状态
                Vehicle vehicleInfo = vehicleService.getVehicleInfo(vehicleCurrent.getVehicleId());
                if(vehicleInfo != null
                        && (VehicleStateInfo.ERROR.equals(vehicleInfo.getState()) || VehicleStateInfo.ONHOOK.equals(vehicleInfo.getState()))
                ){
                    vehicleService.updateVehicleState(vehicleId, VehicleStateInfo.IDLE);
                }
            }
        }

        if (vehicleCurrent.getStateErrorTime() != null) {
            Date parse = DateUtil.parse(vehicleCurrent.getStateErrorTime());
            long betweenDay = DateUtil.between(parse, DateUtil.date(), DateUnit.SECOND);
            if (betweenDay > 5) {
                if (3 != vehicleCurrent.getErrorState()) {
                    Vehicle vehicleInfo = vehicleMsgCacheService.getVehicleInfo(vehicleId);
                    if (vehicleInfo != null && !VehicleStateInfo.ERROR.equals(vehicleInfo.getState()) && !VehicleStateInfo.ONHOOK.equals(vehicleInfo.getState())) {
                        vehicleInfo.setState(VehicleStateInfo.ERROR);
                        vehicleService.updateVehicleState(vehicleId, VehicleStateInfo.ERROR);
                    }
                }
            }
            return vehicleCurrent;
        } else {
            if (3 == vehicleCurrent.getErrorState()) {
                vehicleCurrent.setErrorState(0);
                //TODO:恢复车辆状态
                //直接恢复为空闲
                Vehicle vehicleInfo = vehicleService.getVehicleInfo(vehicleCurrent.getVehicleId());
                if(vehicleInfo != null
                        && (VehicleStateInfo.ERROR.equals(vehicleInfo.getState()) || VehicleStateInfo.ONHOOK.equals(vehicleInfo.getState()))
                ){
                    vehicleService.updateVehicleState(vehicleId, VehicleStateInfo.IDLE);
                }
            }
        }
        return vehicleCurrent;
    }

    /**
     * 指令补发
     *
     * @param vehicleCurrent 车辆当前的
     * @param subtaskPO      子任务阿宝
     */
    private void instructionReissue(VehicleCurrent vehicleCurrent, VehicleSubTaskPO subtaskPO) {
        String vehicleId = vehicleCurrent.getVehicleId();
        String type = subtaskPO.getGeneralType();
        String taskState = subtaskPO.getTaskState();

        switch (type) {
            case VehicleOperationCode.ROUTE:
                //路线指令
                PointDO pointDO = pointService.getPointWithinUncertainty(vehicleCurrent.getX(), vehicleCurrent.getY());
                if (pointDO == null) {
                    log.error("车辆 [ {} ] 位置异常、任务 [ {} ]", vehicleId, subtaskPO);
                    return;
                }
                //已达到目标点
                if (pointDO.getHouseY() == subtaskPO.getTargetX()
                        && pointDO.getHouseY() == subtaskPO.getTargetY()
                        && taskState.equals(VehicleOperationResult.EXECUTION)) {
                    vehicleCorrelationManageService.updateShelfLocation(subtaskPO.getTargetX(), subtaskPO.getTargetY(), vehicleCurrent.getShelfQrcode());
                    vehicleMsgCacheService.delVehicleTask(vehicleId);
                    taskService.notifySubTaskComplete(vehicleId);
                } else {
                    List<Coordinate> steps = subtaskPO.getSteps();
                    //移动任务没有到达终点， 超时说明没有收到移动
                    List<Coordinate> coordinateList = new ArrayList<>();
                    for (int i = 0; i < steps.size(); i++) {
                        Coordinate step = steps.get(i);
                        if (step.getX() == pointDO.getHouseY() && step.getY() == pointDO.getHouseY()) {
                            steps.subList(i, steps.size() - 1);
                        }
                    }
                    if (coordinateList.size() > 0) {
                        operationService.route(steps, vehicleId);
                    }
                }
                break;
            case VehicleOperationCode.CHARGE:
                //充电指令
                //车辆不是充电状态，指令补发
                if (!vehicleCurrent.getState().equals(VehicleStateInfo.CHARGING)
                        && ChargerDirectionEnum.getEnumByDirection(subtaskPO.getChargingOrientation()) != null) {
                    operationService.charge(subtaskPO.getChargingOrientation(), vehicleId);
                }
                break;
            case VehicleOperationCode.STOP_CHARGE:
                //停止充电任务
                //车辆为空闲状态，任务完成
                vehicleMsgCacheService.delVehicleTask(vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
                break;
            case VehicleOperationCode.LIFTUP:
                //顶升任务
                //绑定了货架二维码，且子任务为执行中，任务完成
                if (StrUtil.isNotBlank(vehicleCurrent.getShelfQrcode()) && taskState.equals(VehicleOperationResult.EXECUTION)) {
                    vehicleMsgCacheService.delVehicleTask(vehicleCurrent.getVehicleId());
                    taskService.notifySubTaskComplete(vehicleCurrent.getVehicleId());
                } else {
                    operationService.liftUp(subtaskPO.getShelfQrCode(), vehicleCurrent.getVehicleId());
                }
                break;
            case VehicleOperationCode.PUTWN:
                //放下任务
                //解绑了货架二维码，且子任务为执行中，任务完成
                if (StrUtil.isBlank(vehicleCurrent.getShelfQrcode()) && taskState.equals(VehicleOperationResult.EXECUTION)) {
                    vehicleMsgCacheService.delVehicleTask(vehicleId);
                    taskService.notifySubTaskComplete(vehicleId);
                } else {
                    operationService.putDown(vehicleId, subtaskPO.getShelfQrCode());
                }
                break;
            default:
                break;

        }
    }

    /**
     * 检查补发次数
     *
     * @param vehicleId      车辆标识
     * @param vehicleCurrent 车辆当前的
     * @return boolean
     */
    private boolean checkReissueCount(String vehicleId, VehicleCurrent vehicleCurrent) {
        VehicleReturnMsgPO returnMsgPO = vehicleStateCacheService.getConnectionInfoByChannel(vehicleId);
        int count = returnMsgPO.getReissueCount();
        if (count > AGV_WORK_AROUNND_NUM_LIMIT) {
            //超过20不再补发
            return true;
        }
        ++count;
        returnMsgPO.setReissueCount(count);
        vehicleStateCacheService.setVehicleConnectionInfo(returnMsgPO);
        if (count == AGV_WORK_AROUNND_NUM_LIMIT) {
            log.error("车辆：[ {} ] 指令补发次数20次、将车辆改为error状态！", vehicleId);
            vehicleCurrent.setErrorState(4);
            vehicleService.updateVehicleState(vehicleId, VehicleStateInfo.ERROR);
            vehicleMsgCacheService.setVehicleCurrent(vehicleCurrent);
            return true;
        }
        return false;
    }

    /**
     * 查询二维码
     *
     * @param content 内容
     * @return {@link String}
     */
    private String queryQrCode(VehicleInitContent content) {
        if (StrUtil.isEmpty(content.getQrCode())) {
            return null;
        }
        if ("00000000".equals(content.getQrCode())) {
            VehicleLocationQrCode vehicleLocationQrCodePo = new VehicleLocationQrCode();
            vehicleLocationQrCodePo.setQrCode(content.getQrCode());
            return JSONObject.toJSONString(vehicleLocationQrCodePo);
        }
        //通过二维码获取位置
        VehicleLocationQrCode vehicleLocationQrCode = vehicleCorrelationManageService.getPointByQrCode(content.getQrCode());
        if (vehicleLocationQrCode == null) {
            return null;
        }
        return JSONObject.toJSONString(vehicleLocationQrCode);
    }

    /**
     * 二维码点信息
     *
     * @param content 初始化内容
     * @return {@link String}
     */
    private String qrCodePointInfo(VehicleInitContent content) {
        if (StrUtil.isEmpty(content.getQrCode())) {
            return null;
        }
        VehicleLocationQrCode vehicleLocationQrCodePo = new VehicleLocationQrCode();
        if ("00000000".equals(content.getQrCode())) {
            vehicleLocationQrCodePo.setQrCode(content.getQrCode());
            return JSONObject.toJSONString(vehicleLocationQrCodePo);
        }
        WarehouseMap curUsedMap = warehouseMapRepository.getCurUsedMap();
        if (ObjectUtil.isEmpty(curUsedMap)) {
            log.error("车辆初始化异常、获取启用地图为空！");
            return null;
        }
        List<PointDO> points = pointRepository.getPoints(curUsedMap.getId());
        PointDO pointDO = pointService.getPointByQrCode(content.getQrCode());
        if (CollUtil.isEmpty(points) || ObjectUtil.isEmpty(pointDO)) {
            return null;
        }
        StringBuilder result = new StringBuilder();
        for (PointDO point : points) {
            result.append("[").append(point.getQrCode()).append(":").append(point.getHouseX()).append(",").append(point.getHouseY()).append("]").append(";");
        }
        vehicleLocationQrCodePo.setAllPoint(result.toString());
        vehicleLocationQrCodePo.setQrCode(pointDO.getQrCode());
        vehicleLocationQrCodePo.setX(pointDO.getHouseX());
        vehicleLocationQrCodePo.setY(pointDO.getHouseY());
        String str = JSONUtil.toJsonStr(vehicleLocationQrCodePo);
        return str;
    }

}
