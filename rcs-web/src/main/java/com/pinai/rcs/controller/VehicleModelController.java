package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.dto.VehicleModelDto;
import com.pinai.rcs.service.VehicleModelService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vehicleModel")
@Api(value = "机器人类型", tags = "机器人类型")
@Slf4j
public class VehicleModelController {

    @Autowired
    private VehicleModelService modelService;

    @GetMapping("list")
    public RestResponse list() {
        List<VehicleModelDto> list = modelService.getModelList();
        return RestResponse.ok(list);
    }

}
