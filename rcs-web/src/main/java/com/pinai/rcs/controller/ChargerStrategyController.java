package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.ChargerStrategyConverter;
import com.pinai.rcs.entity.db.ChargerStrategy;
import com.pinai.rcs.entity.req.ChargerStrategyReq;
import com.pinai.rcs.service.ChargerStrategyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chargerStrategy")
@Api(value = "充电策略", tags = "充电策略")
@Slf4j
public class ChargerStrategyController {

    @Autowired
    private ChargerStrategyService strategyService;

    @ApiOperation(value = "获取充电策略")
    @GetMapping("/info")
    public RestResponse list() {
        ChargerStrategy strategy = strategyService.getOne(null);
        return RestResponse.ok(strategy);
    }

    @ApiOperation(value = "保存策略信息")
    @PostMapping("update")
    public RestResponse update(@RequestBody @Validated ChargerStrategyReq req) {
        ChargerStrategy chargerStrategy = ChargerStrategyConverter.INSTANCE.VehicleAddReq(req);
        if (req.getId() != null) {
            strategyService.updateById(chargerStrategy);
        } else {
            strategyService.save(chargerStrategy);
        }
        return RestResponse.OK_VOID;
    }

}
