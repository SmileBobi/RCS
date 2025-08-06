package com.pinai.rcs.controller;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehiclePageQuery;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.service.VehicleCurrentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicleCurrent")
@Api(value = "车辆实时信息", tags = "车辆实时信息")
@Slf4j
public class VehicleCurrentController {
    @Autowired
    private VehicleCurrentService currentService;

    @ApiOperation(value = "分页查询车辆实时信息")
    @PostMapping("/list")
    public RestResponse list(@RequestBody @Validated VehiclePageQuery pageQuery) {
        Page<VehicleCurrent> vehiclePage = currentService.getVehiclePageList(pageQuery);
        PageResult<VehicleCurrent> result = new PageResult<>((int) vehiclePage.getTotal(), vehiclePage.getRecords());
        log.info("VehicleCurrent pageQuery: [{}]", JSONUtil.toJsonStr(vehiclePage));
        return RestResponse.ok(result);
    }
}
