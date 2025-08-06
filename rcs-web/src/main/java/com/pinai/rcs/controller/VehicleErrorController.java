package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.VehicleErrorPageQuery;
import com.pinai.rcs.converter.VehicleErrorConverter;
import com.pinai.rcs.entity.db.VehicleError;
import com.pinai.rcs.entity.req.VehicleErrorAddReq;
import com.pinai.rcs.entity.req.VehicleErrorUpdateReq;
import com.pinai.rcs.service.VehicleErrorService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/vehicleError")
@Api(value = "小车异常类型管理", tags = "小车异常类型管理")
@Slf4j
public class VehicleErrorController {

    @Autowired
    private VehicleErrorService vehicleErrorService;

    @ApiOperation(value = "增加异常信息")
    @PostMapping("/add")
    @ResponseBody
    public RestResponse add(@RequestBody @Validated VehicleErrorAddReq vehicleErrorAddReq){
        VehicleError vehicleError = VehicleErrorConverter.INSTANCE.VEARToVehicleError(vehicleErrorAddReq);
        log.info("小车异常类型：{}", vehicleError);
        return vehicleErrorService.saveData(vehicleError);
    }

    @ApiOperation(value = "查询异常列表")
    @PostMapping("/selectList")
    @ResponseBody
    public RestResponse selectList(@RequestBody @Validated VehicleErrorPageQuery vehicleErrorPageQuery){
        log.info("小车异常查询：{}", vehicleErrorPageQuery);
        return RestResponse.ok(vehicleErrorService.selectList(vehicleErrorPageQuery));
    }

    @ApiOperation(value = "删除异常")
    @GetMapping("/delete/{id}")
    public RestResponse delete(@PathVariable(value="id") Long id){
        log.info("小车异常删除id：{}", id);
        return RestResponse.ok(vehicleErrorService.removeById(id));
    }

    @ApiOperation(value = "修改异常信息")
    @PostMapping("/updateErrorInfo")
    @ResponseBody
    public RestResponse updateErrorInfo(@RequestBody @Validated VehicleErrorUpdateReq vehicleErrorUpdateReq){
        VehicleError vehicleError = VehicleErrorConverter.INSTANCE.VEURToVehicleError(vehicleErrorUpdateReq);
        log.info("小车异常类型：{}", vehicleError);
        return vehicleErrorService.updateData(vehicleError);
    }
}
