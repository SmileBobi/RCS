package com.pinai.rcs.service.abstractoperation;


import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.converter.VehicleInstructionTaskConverter;
import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Amr 车辆分析任务
 *
 * @author pinai
 * @date 2021/11/17
 */
@Component
@Slf4j
public class AmrVehicleAnalysisTask extends AbstractVehicleAnalysisTask<AmrInstructionIssuedDto> {


    @Override
    public boolean analysisTask(AmrInstructionIssuedDto instructionIssuedDto) {
        try {
            VehicleSubTaskPO task = VehicleInstructionTaskConverter.INSTANCE.amrInstructionConversionTask(instructionIssuedDto);
            task.setDeviceTypeEnum(DeviceTypeEnum.AMR);
            uniteCheck(task);
            taskProcessing(task);
            boolean insertQueueResult = msgService.pushMsgToVehicleQueue(initSendMessage(JSONObject.toJSONString(instructionIssuedDto)), task.getVehicleId());
            if (insertQueueResult) {
                log.info("AMR:指令添加队列：[{}]", JSONObject.toJSONString(instructionIssuedDto));
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void vehicleTaskCheck(VehicleDispatchDto vehicleInfo, VehicleSubTaskPO vehicleSubTask) {
        String vehicleId = vehicleSubTask.getVehicleId();
        VehicleOperationEnum operationEnum = VehicleOperationEnum.getEnumByCode(vehicleSubTask.getGeneralType());
        if (ObjectUtil.isNull(operationEnum)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_OPERATION_IS_NULL);
        }
        switch (operationEnum) {
            case AMR_MOVE:
                //点位、方向、商品信息
                if (vehicleInfo.getX().equals(vehicleSubTask.getX()) && vehicleInfo.getY().equals(vehicleSubTask.getY())) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_CURRENT_TASK_SAME_COORDINATES, vehicleId, vehicleSubTask.getX(), vehicleSubTask.getY());
                }
                break;
            case AMR_CHARGE:
                break;
            case AMR_STOP_CHARGE:
                if (!vehicleInfo.getCurrentState().equals(VehicleStateInfo.CHARGING)) {
                    throw new BusinessException(VehicleResponseCode.VEHICLE_INSTRUCTION_NOT_YET_PROCESSED, operationEnum);
                }
                break;
            default:
                throw new BusinessException(VehicleResponseCode.VEHICLE_STATE_NOT_CHARGING, vehicleId);
        }
    }

    @Override
    public void taskProcessing(VehicleSubTaskPO task) {

    }
}
