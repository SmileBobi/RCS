package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.converter.VehicleOperationConverter;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.service.VehicleDispatchService;
import com.pinai.rcs.service.netty.service.VehicleAmrInstructionService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

/**
 * @author pinai
 */
@RestController
@RequestMapping("/vehicleDispatch")
@Api(value = "调度管理", tags = "调度管理")
@Slf4j
public class VehicleDispatchController implements Serializable {

    @Autowired
    private VehicleDispatchService vehicleDispatchService;

    @Autowired
    private VehicleOperationService vehicleOperationService;

    @Autowired
    private VehicleAmrInstructionService vehicleAmrInstructionService;

    @ApiOperation(value = "AMR移动任务")
    @PostMapping("/amrTaskMove")
    public RestResponse taskMove(@RequestBody @Validated AmrDispatchReq dispatchReq) {
        boolean move = vehicleAmrInstructionService.taskMove(dispatchReq.getVehicleId(), dispatchReq.getTheta(), dispatchReq.getX(), dispatchReq.getY(), dispatchReq.getPointName(), dispatchReq.getAmrCommodityDtoList());
        return RestResponse.ok(move);
    }

    @ApiOperation(value = "AMR充电")
    @PostMapping("/amrCharging")
    public RestResponse amrCharging(@RequestBody @Validated AmrDispatchReq dispatchReq) {
        boolean charge = vehicleAmrInstructionService.charge(dispatchReq.getVehicleId(), dispatchReq.getTheta(), dispatchReq.getX(), dispatchReq.getY());
        return RestResponse.ok(charge);
    }

    @ApiOperation(value = "AMR停止充电")
    @PostMapping("/amrStopCharging")
    public RestResponse amrStopCharging(@RequestBody @Validated AmrDispatchReq dispatchReq) {
        boolean stopCharge = vehicleAmrInstructionService.stopCharge(dispatchReq.getVehicleId(), dispatchReq.getTheta(), dispatchReq.getX(), dispatchReq.getY());
        return RestResponse.ok(stopCharge);
    }

    @ApiOperation(value = "车辆充电")
    @GetMapping("/vehicleCharging/{vehicleId}")
    public RestResponse vehicleCharging(@PathVariable String vehicleId) {
        return RestResponse.ok(vehicleDispatchService.createInstruction(vehicleId, VehicleOperationEnum.AMR_CHARGE));
    }

    @ApiOperation(value = "AGV停止指令")
    @GetMapping("noCharging/{vehicleId}")
    public RestResponse noCharging(@PathVariable String vehicleId) {
        boolean charge = vehicleOperationService.stopCharge(vehicleId);
        if (charge) {
            return RestResponse.OK_VOID;
        }
        return RestResponse.FAIL_SERVER_ERROR;
    }

    @ApiOperation(value = "AGV车辆恢复")
    @GetMapping("recover/{vehicleId}")
    public RestResponse recover(@PathVariable String vehicleId) {
        boolean recover = vehicleOperationService.recover(vehicleId);
        if (recover) {
            return RestResponse.OK_VOID;
        }
        return RestResponse.FAIL_SERVER_ERROR;
    }

    @ApiOperation(value = "AGV指令发送")
    @GetMapping
    public RestResponse sendVehicleInstruction(@RequestBody VehicleInstructionTaskReq vehicleInstruction) {
        VehicleOperationFeedback operationFeedback = VehicleOperationConverter.INSTANCE.VehicleOperationFeedback(vehicleInstruction);
        boolean result = vehicleDispatchService.sendTask(operationFeedback);
        if (result) {
            return RestResponse.OK_VOID;
        }
        return RestResponse.FAIL_SERVER_ERROR;
    }
}
