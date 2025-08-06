package com.pinai.rcs.service.abstractoperation;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.converter.VehicleInstructionTaskConverter;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 自主移动小车车分析任务
 *
 * @author pinai
 * @date 2021/11/25
 */
@Component
@Slf4j
public class AgvVehicleAnalysisTask extends AbstractVehicleAnalysisTask<VehicleOperationFeedback> {

    @Override
    public boolean analysisTask(VehicleOperationFeedback vehicleOperationFeedback) {
        try {
            VehicleSubTaskPO task = VehicleInstructionTaskConverter.INSTANCE.agvInstructionConversionTask(vehicleOperationFeedback);
            task.setStartTime(DateUtil.now());
            task.setTaskState(VehicleOperationResult.SEND);
            task.setDeviceTypeEnum(DeviceTypeEnum.AGV);
            uniteCheck(task);
            taskProcessing(task);
            boolean insertQueueResult = msgService.pushMsgToVehicleQueue(initSendMessage(JSONObject.toJSONString(vehicleOperationFeedback)), task.getVehicleId());
            if (insertQueueResult) {
                log.info("AGV:指令添加队列：[{}]", JSONObject.toJSONString(vehicleOperationFeedback));
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        } catch (Exception e) {
            log.error("AGV分析任务：", e);
            return false;
        }
    }

    @Override
    public void vehicleTaskCheck(VehicleDispatchDto vehicleDispatchDto, VehicleSubTaskPO vehicleSubTask) {
        String vehicleId = vehicleSubTask.getVehicleId();
        AgvVehicleOperationEnum operationEnum = AgvVehicleOperationEnum.getEnumByCode(vehicleSubTask.getGeneralType());
        if (ObjectUtil.isNull(operationEnum)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_OPERATION_IS_NULL);
        }
        VehicleSubTaskPO oldTask = msgCacheService.getVehicleTask(vehicleId);
        switch (operationEnum) {
            case MOVE:
                if (vehicleSubTask.getX() == 0 || vehicleSubTask.getY() == 0) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_TASK_PARAM_ERROR, operationEnum);
                }
                if (ObjectUtil.isNull(oldTask)) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_PREMISE_TASK_IS_NULL, operationEnum);
                }
                break;
            case LIFTUP:
            case PUTWN:
                if (StrUtil.isEmpty(vehicleSubTask.getShelfQrCode())) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_TASK_PARAM_ERROR, operationEnum);
                }
                break;
            case CHARGE:
                if(ChargerDirectionEnum.getEnumByDirection(vehicleSubTask.getChargingOrientation()) == null){
                    throw new BusinessException(VehicleResponseCode.VEHICLE_TASK_PARAM_ERROR, operationEnum);
                }
                break;
            case PAUSE:
                if (ObjectUtil.isNull(oldTask)) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_PREMISE_TASK_IS_NULL, operationEnum);
                }
                break;
            case RECOVER:
                if (ObjectUtil.isNull(oldTask)) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_PREMISE_TASK_IS_NULL, operationEnum);
                }
                if (vehicleDispatchDto.getCurrentState().equals(VehicleStateInfo.PAUSE)) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_PREMISE_TASK_IS_NULL, operationEnum);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void taskProcessing(VehicleSubTaskPO task) {
        AgvVehicleOperationEnum operationEnum = AgvVehicleOperationEnum.getEnumByCode(task.getGeneralType());
        VehicleSubTaskPO vehicleTask = msgCacheService.getVehicleTask(task.getVehicleId());
        switch (Objects.requireNonNull(operationEnum)) {
            case ROUTE:
                Coordinate target = task.getSteps().get(task.getSteps().size() - 1);
                task.setTargetX(target.getX());
                task.setTargetY(target.getY());
                Coordinate start = task.getSteps().get(0);
                task.setStartingX(start.getX());
                task.setStartingY(start.getY());
                break;
            case MOVE:
                task = vehicleTask;
                task.setX(task.getX());
                task.setY(task.getY());
                break;
            case PAUSE:
            case RECOVER:
                task = vehicleTask;
                break;
            default:
                break;
        }
        msgCacheService.saveVehicleTask(task, task.getVehicleId());
    }
}
