package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehicleErrorRecordPageQuery;
import com.pinai.rcs.converter.VehicleErrorConverter;
import com.pinai.rcs.entity.db.VehicleErrorRecord;
import com.pinai.rcs.entity.req.VehicleErrorRecordAddReq;
import com.pinai.rcs.service.VehicleErrorRecordService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/vehicleErrorRecord")
@Api(value = "小车异常记录管理", tags = "小车异常记录管理")
@Slf4j
public class VehicleErrorRecordController {

    @Autowired
    private VehicleErrorRecordService vehicleErrorRecordService;

    @ApiOperation(value = "增加异常预警信息")
    @PostMapping("/add")
    @ResponseBody
    public RestResponse add(@RequestBody @Validated VehicleErrorRecordAddReq vehicleErrorRecordAddReq){
        VehicleErrorRecord vehicleErrorRecord = VehicleErrorConverter.INSTANCE.VERAToVehicleErrorRecord(vehicleErrorRecordAddReq);
        log.info("添加小车异常预警信息：{}", vehicleErrorRecord);
        return vehicleErrorRecordService.saveData(vehicleErrorRecord);
    }

    @ApiOperation(value = "异常预警页面初始化数据查询")
    @PostMapping("/selectInitialData")
    @ResponseBody
    public RestResponse selectInitialData(@RequestBody @Validated VehicleErrorRecordPageQuery vehicleErrorRecordPageQuery){
        log.info("小车异常预警信息查询：{}", vehicleErrorRecordPageQuery);
        return RestResponse.ok(vehicleErrorRecordService.selectInitialData(vehicleErrorRecordPageQuery));
    }

    @ApiOperation(value = "关闭小车异常")
    @GetMapping("/closeErrorRecord/{id}")
    public RestResponse closeErrorRecord(@PathVariable(value="id") Long id){
        log.info("关闭小车异常：{}", id);
        return vehicleErrorRecordService.closeErrorRecord(id);
    }
}
