package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.constant.ChargerDirectionEnum;
import com.pinai.rcs.constant.VehicleOperationCode;
import com.pinai.rcs.constant.VehicleOperationResult;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import com.pinai.rcs.service.ShelfService;
import com.pinai.rcs.service.TaskService;
import com.pinai.rcs.service.netty.service.VehicleCorrelationManageService;
import com.pinai.rcs.service.netty.service.VehicleMsgCacheService;
import com.pinai.rcs.service.netty.service.VehicleNettySendMsgService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class VehicleOperationServiceImpl implements VehicleOperationService {

    @Autowired
    private VehicleNettySendMsgService msgService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private ShelfService shelfService;

    @Autowired
    ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private VehicleCorrelationManageService vehicleCorrelationManageService;

    @Autowired
    private VehicleMsgCacheService vehicleMsgCacheService;

    private VehicleSubTaskPO initVehicleSubTask(String taskType, String vehicleId) {
        VehicleSubTaskPO vehicleSubTaskPO = new VehicleSubTaskPO();
        vehicleSubTaskPO.setOperationId(IdUtil.simpleUUID());
        vehicleSubTaskPO.setGeneralType(taskType);
        vehicleSubTaskPO.setStartTime(DateUtil.now());
        vehicleSubTaskPO.setTaskState(VehicleOperationResult.SEND);
        vehicleSubTaskPO.setVehicleId(vehicleId);
        return vehicleSubTaskPO;
    }

    @Override
    public boolean move(int x, int y, String vehicleId) {
        if (x == 0 || y == 0) {
            return false;
        }
        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);

        if (vehicleTask == null) {
            log.info("move 指令 必须先发送路径！");
            return false;
        }
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationId(vehicleTask.getOperationId());
        operationFeedback.setOperationCode(VehicleOperationCode.MOVE);
        operationFeedback.setX(x);
        operationFeedback.setY(y);

        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.MOVE, vehicleId);
        subTaskPO.setOperationId(vehicleTask.getOperationId());
        subTaskPO.setY(y);
        subTaskPO.setX(x);
        subTaskPO.setShelfQrCode(vehicleTask.getShelfQrCode());
        log.info("执行move方法");
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean route(List<Coordinate> steps, String vehicleId) {
        if (steps == null || steps.isEmpty()) {
            return false;
        }
        log.info("执行路径：{}",steps);
        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.ROUTE, vehicleId);
        subTaskPO.setSteps(steps);
        Coordinate target = steps.get(steps.size() - 1);
        subTaskPO.setTargetX(target.getX());
        subTaskPO.setTargetY(target.getY());
        Coordinate start = steps.get(0);
        subTaskPO.setStartingX(start.getX());
        subTaskPO.setStartingY(start.getY());
        //路径只有一个代表终点就是起点，直接通知任务执行下一步
        if (steps.size() == 1) {
            VehicleCurrent vehicleCurrent = vehicleMsgCacheService.getVehicleCurrent(vehicleId);
            log.info("已到达终点");
            if (StrUtil.isNotBlank(vehicleCurrent.getShelfQrcode())) {
                log.info("更新货架信息");
                vehicleCorrelationManageService.updateShelfLocation(vehicleCurrent.getX(), vehicleCurrent.getY(), vehicleCurrent.getShelfQrcode());
            }
            //通知车辆当前子任务完成
            threadPoolTaskExecutor.execute(() -> {
                log.info("vehicle:{} notifySubTaskComplete move target is location", vehicleId);
                taskService.notifySubTaskComplete(vehicleId);
            });
        }
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setSteps(steps);
        operationFeedback.setOperationCode(VehicleOperationCode.ROUTE);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        log.info("执行route方法");
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean pause(String vehicleId) {
        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);

        //如果是ROUTE指令、则判断是不是最后一个点、如果是最后一个点、则直接返回true、
        if (vehicleTask.getGeneralType().equals(VehicleOperationCode.ROUTE)) {
            List<Coordinate> steps = vehicleTask.getSteps();
            Coordinate coordinates = steps.get(steps.size() - 1);
            int targetX = vehicleTask.getTargetX();
            int targetY = vehicleTask.getTargetY();
            if (coordinates.getX() == targetX && coordinates.getY() == targetY) {
                log.info("车辆是最后一个点,返回[ true ]");
                return true;
            }
        }
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationCode(VehicleOperationCode.PAUSE);

        if (vehicleTask == null) {
            log.error("车辆当前暂无任务");
            return false;
        }

        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.PAUSE, vehicleId);

        operationFeedback.setOperationId(vehicleTask.getOperationId());
        log.info("执行pause方法");
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean liftUp(String qrCode, String vehicleId) {
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setQrCode(qrCode);
        operationFeedback.setOperationCode(VehicleOperationCode.LIFTUP);

        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.LIFTUP, vehicleId);
        subTaskPO.setShelfQrCode(qrCode);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean putDown(String vehicleId, String qrCode) {
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationCode(VehicleOperationCode.PUTWN);
        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.PUTWN, vehicleId);
        subTaskPO.setShelfQrCode(qrCode);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean charge(int evChargeDirection, String vehicleId) {
        if(ChargerDirectionEnum.getEnumByDirection(evChargeDirection) == null){
            log.error("充电桩角度不正确:[{}]",evChargeDirection);
            return false;
        }
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setEvChargeDirection(evChargeDirection);
        operationFeedback.setOperationCode(VehicleOperationCode.CHARGE);

        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.CHARGE, vehicleId);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        //设置充电头方向
        subTaskPO.setChargingOrientation(evChargeDirection);
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean stopCharge(String vehicleId) {
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationCode(VehicleOperationCode.STOP_CHARGE);
        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.STOP_CHARGE, vehicleId);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean anewRoutePlanning(String vehicleId) {
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationCode(VehicleOperationCode.REROUTE);
        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.REROUTE, vehicleId);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean recover(String vehicleId) {
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationCode(VehicleOperationCode.RECOVER);

        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);

        if (vehicleTask == null) {
            log.info("车辆当前暂无任务,返回[ true ]");
            return true;
        }

        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.RECOVER, vehicleId);

        operationFeedback.setOperationId(vehicleTask.getOperationId());

        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }

    @Override
    public boolean stop(String vehicleId) {
        VehicleOperationFeedback operationFeedback = new VehicleOperationFeedback();
        operationFeedback.setAgvId(vehicleId);
        operationFeedback.setOperationCode(VehicleOperationCode.STOP);
        VehicleSubTaskPO subTaskPO = initVehicleSubTask(VehicleOperationCode.STOP, vehicleId);
        operationFeedback.setOperationId(subTaskPO.getOperationId());
        return msgService.analysisTask(vehicleId, operationFeedback, subTaskPO);
    }
}
