package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.req.AgvInstructionReq;
import com.pinai.rcs.service.abstractoperation.AgvInstruction;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;

/**
 * @author pinai
 */
@RestController
@RequestMapping("/instruction")
@Api(value = "instruction", tags = "instruction")
@Slf4j
public class InstructionTestController implements Serializable {

    private final AgvInstruction agvInstruction;

    public InstructionTestController(AgvInstruction agvInstruction) {
        this.agvInstruction = agvInstruction;
    }

    @PostMapping("agvMove")
    public RestResponse agvMove(@RequestBody @Validated AgvInstructionReq instruction) {
        boolean move = agvInstruction.move(instruction.getX(), instruction.getY(), instruction.getVehicleId());
        return move ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }

    @PostMapping("agvRoute")
    public RestResponse agvRoute(@RequestBody @Validated AgvInstructionReq instruction) {
        boolean agvRoute = agvInstruction.route(instruction.getSteps(), instruction.getVehicleId());
        return agvRoute ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }

    @PostMapping("liftUp")
    public RestResponse liftUp(@RequestBody @Validated AgvInstructionReq instruction) {
        boolean agvRoute = agvInstruction.liftUp(instruction.getQrCode(), instruction.getVehicleId());
        return agvRoute ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }

    @PostMapping("putDown")
    public RestResponse putDown(@RequestBody @Validated AgvInstructionReq instruction) {
        boolean agvRoute = agvInstruction.putDown(instruction.getVehicleId(), instruction.getQrCode());
        return agvRoute ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }

    @PostMapping("agvCharge")
    public RestResponse agvCharge(@RequestBody @Validated AgvInstructionReq instruction) {
        boolean agvRoute = agvInstruction.charge(instruction.getVehicleId(), instruction.getEvChargeDirection());
        return agvRoute ? RestResponse.OK_VOID : RestResponse.FAIL_SERVER_ERROR;
    }
}
