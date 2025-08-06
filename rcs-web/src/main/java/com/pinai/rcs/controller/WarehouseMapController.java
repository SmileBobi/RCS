package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.WarehouseMapPageQuery;
import com.pinai.rcs.converter.WarehouseMapConverter;
import com.pinai.rcs.entity.req.WarehouseMapAddReq;
import com.pinai.rcs.entity.req.WarehouseMapUpdateReq;
import com.pinai.rcs.service.WarehouseMapService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/warehouseMap")
@Api(value = "地图管理", tags = "地图管理")
@Slf4j
public class WarehouseMapController {
    @Autowired
    private WarehouseMapService warsehouseMapService;

    @ApiOperation(value = "地图管理页面初始化")
    @PostMapping("/initialization")
    @ResponseBody
    public RestResponse selectList(@RequestBody @Validated WarehouseMapPageQuery warehouseMapPageQuery){
        return RestResponse.ok(warsehouseMapService.initialization(warehouseMapPageQuery));
    }

    @ApiOperation(value = "创建地图")
    @PostMapping("/add")
    @ResponseBody
    public RestResponse add(@RequestBody @Validated WarehouseMapAddReq warehouseMapAddReq){
        return warsehouseMapService.createMap(WarehouseMapConverter.INSTANCE.WarsehouseMapAddReq(warehouseMapAddReq));
    }

    @ApiOperation(value = "启用/禁用/删除地图")
    @PostMapping("/updateMap")
    @ResponseBody
    public RestResponse update(@RequestBody @Validated WarehouseMapUpdateReq wMUReq){
        return warsehouseMapService.updateMap(wMUReq);
    }

    @ApiOperation(value = "获取地图数据")
    @PostMapping("/getWarehouseMap")
    @ResponseBody
    public RestResponse getWarehouseMap(){
        return RestResponse.ok(warsehouseMapService.getEnableMap());
    }
}
