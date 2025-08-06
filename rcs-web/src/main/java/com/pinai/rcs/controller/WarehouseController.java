package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.entity.db.Warehouse;
import com.pinai.rcs.service.WarehouseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/warehouse")
@Api(value = "仓库信息", tags = "仓库信息")
@Slf4j
public class WarehouseController {
    @Autowired
    private WarehouseService warsehouseService;

    @ApiOperation(value = "查询所有仓库信息")
    @GetMapping("list")
    public RestResponse list(){
        List<Warehouse> list = warsehouseService.getAllWarehouse();
        return RestResponse.ok(list);
    }
}
