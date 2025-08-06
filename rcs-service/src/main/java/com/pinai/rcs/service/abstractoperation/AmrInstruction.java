package com.pinai.rcs.service.abstractoperation;

import cn.hutool.core.util.IdUtil;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * amr指令
 *
 * @author pinai
 * @date 2021/11/23
 */
public class AmrInstruction extends AbstractTaskInstruction<AmrInstructionIssuedDto> {

    @Autowired
    private AmrVehicleAnalysisTask analysisTask;

    @Override
    public AmrInstructionIssuedDto initInstruction(String vehicleId, String operationCode) {
        return AmrInstructionIssuedDto.builder().operationId(IdUtil.simpleUUID()).operationCode(operationCode).build();
    }

    public AmrInstructionIssuedDto initInstruction(String vehicleId, String operationCode, double theta, int x, int y) {
        AmrInstructionIssuedDto instruction = initInstruction(vehicleId, operationCode);
        instruction.setX(x);
        instruction.setY(y);
        instruction.setTheta(theta);
        return instruction;
    }

    public AmrInstructionIssuedDto initInstruction(String vehicleId, String operationCode, double theta, int x, int y, String pointName, List<AmrCommodityDto> commodityDtoList) {
        AmrInstructionIssuedDto instruction = initInstruction(vehicleId, operationCode, theta, x, y);
        instruction.setPointName(pointName);
        instruction.setAmrCommodityDtoList(commodityDtoList);
        return instruction;
    }

    /**
     * 移动
     *
     * @param vehicleId        车辆编号
     * @param theta            θ
     * @param x                x
     * @param y                y
     * @param pointName        点的名字
     * @param commodityDtoList 商品dto列表
     * @return boolean
     */
    public boolean taskMove(String vehicleId, double theta, int x, int y, String pointName, List<AmrCommodityDto> commodityDtoList) {
        AmrInstructionIssuedDto instruction = initInstruction(vehicleId, VehicleOperationEnum.AMR_MOVE.getCode(), theta, x, y, pointName, commodityDtoList);
        return analysisTask.analysisTask(instruction);
    }

    public boolean charge(String vehicleId, double theta, int x, int y) {
        AmrInstructionIssuedDto instruction = initInstruction(vehicleId, VehicleOperationEnum.AMR_CHARGE.getCode(), theta, x, y);
        return analysisTask.analysisTask(instruction);
    }

    public boolean stopCharge(String vehicleId, double theta, int x, int y) {
        AmrInstructionIssuedDto instruction = initInstruction(vehicleId, VehicleOperationEnum.AMR_STOP_CHARGE.getCode(), theta, x, y);
        return analysisTask.analysisTask(instruction);
    }

    public boolean relocation(String vehicleId, double theta, int x, int y) {
        AmrInstructionIssuedDto instruction = initInstruction(vehicleId, VehicleOperationEnum.AMR_INITIAL_POSE.getCode(), theta, x, y);
        return analysisTask.analysisTask(instruction);
    }
}
