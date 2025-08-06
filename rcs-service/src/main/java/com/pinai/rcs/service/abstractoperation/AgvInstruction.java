package com.pinai.rcs.service.abstractoperation;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 自主移动小车指令
 *
 * @author pinai
 * @date 2021/11/23
 */
@Component
public class AgvInstruction extends AbstractTaskInstruction<VehicleOperationFeedback> {

    @Autowired
    private AgvVehicleAnalysisTask analysisTask;

    @Override
    public VehicleOperationFeedback initInstruction(String vehicleId, String operationCode) {
        VehicleOperationFeedback operation = new VehicleOperationFeedback();
        operation.setAgvId(vehicleId);
        operation.setOperationCode(operationCode);
        operation.setOperationId(IdUtil.simpleUUID());
        return operation;
    }

    public VehicleOperationFeedback initInstruction(String vehicleId, String operationCode, int x, int y) {
        VehicleOperationFeedback operation = initInstruction(vehicleId, operationCode);
        operation.setX(x);
        operation.setY(y);
        return operation;
    }

    public VehicleOperationFeedback initInstruction(String vehicleId, String operationCode, List<Coordinate> steps) {
        VehicleOperationFeedback operation = initInstruction(vehicleId, operationCode);
        operation.setSteps(steps);
        return operation;
    }


    public VehicleOperationFeedback initInstruction(String vehicleId, String operationCode, int evChargeDirection) {
        VehicleOperationFeedback operation = initInstruction(vehicleId, operationCode);
        operation.setEvChargeDirection(evChargeDirection);
        return operation;
    }

    public VehicleOperationFeedback initInstruction(String vehicleId, String operationCode, String qrCode) {
        VehicleOperationFeedback operation = initInstruction(vehicleId, operationCode);
        operation.setQrCode(qrCode);
        return operation;
    }

    public boolean move(int x, int y, String vehicleId) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.MOVE.getCode(), x, y);
        return analysisTask.analysisTask(instruction);
    }

    public boolean route(List<Coordinate> steps, String vehicleId) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.ROUTE.getCode(), steps);
        return analysisTask.analysisTask(instruction);
    }

    public boolean charge(String vehicleId, int evChargeDirection) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.CHARGE.getCode(), evChargeDirection);
        return analysisTask.analysisTask(instruction);
    }

    public boolean stopCharge(String vehicleId) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.STOP_CHARGE.getCode());
        return analysisTask.analysisTask(instruction);
    }

    public boolean liftUp(String qrCode, String vehicleId) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.LIFTUP.getCode(), qrCode);
        return analysisTask.analysisTask(instruction);
    }

    public boolean putDown(String vehicleId, String qrCode) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.PUTWN.getCode(), qrCode);
        return analysisTask.analysisTask(instruction);
    }

    public boolean recover(String vehicleId) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.RECOVER.getCode());
        return analysisTask.analysisTask(instruction);
    }

    public boolean pause(String vehicleId) {
        VehicleOperationFeedback instruction = initInstruction(vehicleId, AgvVehicleOperationEnum.PAUSE.getCode());
        return analysisTask.analysisTask(instruction);
    }

}
