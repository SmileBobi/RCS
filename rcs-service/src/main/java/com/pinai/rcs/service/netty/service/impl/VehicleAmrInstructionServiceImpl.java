package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.VehicleMsgFactory;
import com.pinai.rcs.constant.VehicleOperationCode;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import com.pinai.rcs.service.netty.service.VehicleAmrAnalysisTaskService;
import com.pinai.rcs.service.netty.service.VehicleAmrInstructionService;
import com.pinai.rcs.service.netty.service.VehicleMsgCacheService;
import jodd.util.StringUtil;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 车辆amr 指令实现服务
 *
 * @author pinai
 * @date 2021/10/26
 */
@Service
public class VehicleAmrInstructionServiceImpl implements VehicleAmrInstructionService {

    @Autowired
    private VehicleAmrAnalysisTaskService vehicleAmrAnalysisTaskService;

    @Autowired
    private VehicleMsgCacheService vehicleMsgCacheService;

    @Override
    public boolean taskMove(String amrId, double theta, int x, int y, String pointName, List<AmrCommodityDto> commodityDtoList) {
        AmrInstructionIssuedDto instructionIssuedDto = AmrInstructionIssuedDto.builder()
                .operationId(IdUtil.simpleUUID())
                .operationCode(VehicleOperationEnum.AMR_MOVE.getCode())
                .amrId(amrId)
                .pointName(pointName)
                .x(x)
                .y(y)
                .theta(theta)
                .amrCommodityDtoList(commodityDtoList)
                .build();
        return vehicleAmrAnalysisTaskService.analysisTask(VehicleOperationEnum.AMR_MOVE.getCode(), instructionIssuedDto);
    }

    @Override
    public boolean pause(String amrId) {
        AmrInstructionIssuedDto instructionIssuedDto = AmrInstructionIssuedDto.builder()
                .operationId(IdUtil.simpleUUID())
                .operationCode(VehicleOperationEnum.AMR_PAUSE.getCode())
                .amrId(amrId)
                .build();
        return vehicleAmrAnalysisTaskService.analysisTask(VehicleOperationEnum.AMR_PAUSE.getCode(), instructionIssuedDto);
    }

    @Override
    public boolean recover(String amrId) {
        AmrInstructionIssuedDto instructionIssuedDto = AmrInstructionIssuedDto.builder()
                .operationId(IdUtil.simpleUUID())
                .operationCode(VehicleOperationEnum.AMR_RECOVER.getCode())
                .amrId(amrId)
                .build();
        return vehicleAmrAnalysisTaskService.analysisTask(VehicleOperationEnum.AMR_RECOVER.getCode(), instructionIssuedDto);
    }

    @Override
    public boolean charge(String amrId, double theta, int x, int y) {
        AmrInstructionIssuedDto instructionIssuedDto = AmrInstructionIssuedDto.builder()
                .operationId(IdUtil.simpleUUID())
                .operationCode(VehicleOperationEnum.AMR_CHARGE.getCode())
                .amrId(amrId)
                .x(x)
                .y(y)
                .theta(theta)
                .build();
        return vehicleAmrAnalysisTaskService.analysisTask(VehicleOperationEnum.AMR_CHARGE.getCode(), instructionIssuedDto);
    }

    @Override
    public boolean stopCharge(String amrId, double theta, int x, int y) {
        AmrInstructionIssuedDto instructionIssuedDto = AmrInstructionIssuedDto.builder()
                .operationId(IdUtil.simpleUUID())
                .operationCode(VehicleOperationEnum.AMR_STOP_CHARGE.getCode())
                .amrId(amrId)
                .x(x)
                .y(y)
                .theta(theta)
                .build();
        return vehicleAmrAnalysisTaskService.analysisTask(VehicleOperationEnum.AMR_STOP_CHARGE.getCode(), instructionIssuedDto);
    }

    @Override
    public boolean relocation(String amrId, double theta, int x, int y) {
        AmrInstructionIssuedDto instructionIssuedDto = AmrInstructionIssuedDto.builder()
                .operationId(IdUtil.simpleUUID())
                .operationCode(VehicleOperationEnum.AMR_INITIAL_POSE.getCode())
                .amrId(amrId)
                .x(x)
                .y(y)
                .theta(theta)
                .build();
        return vehicleAmrAnalysisTaskService.analysisTask(VehicleOperationEnum.AMR_INITIAL_POSE.getCode(), instructionIssuedDto);
    }
}
