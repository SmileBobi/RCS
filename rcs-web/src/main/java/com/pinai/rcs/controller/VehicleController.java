package com.pinai.rcs.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.ResponseCode;
import com.pinai.rcs.common.page.VehiclePageQuery;
import com.pinai.rcs.constant.VehicleEnableStateType;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.converter.VehicleConverter;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.dto.VehicleNumDto;
import com.pinai.rcs.entity.req.VehicleAddReq;
import com.pinai.rcs.entity.req.VehicleNumQueryReq;
import com.pinai.rcs.entity.req.VehicleUpdateReq;
import com.pinai.rcs.entity.resp.VehicleQueryResp;
import com.pinai.rcs.service.VehicleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicle")
@Api(value = "车辆信息", tags = "车辆信息")
@Slf4j
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @ApiOperation(value = "分页查询车辆信息")
    @PostMapping("/list")
    public RestResponse list(@RequestBody @Validated VehiclePageQuery pageQuery) {
        List<Vehicle> list = vehicleService.list();
        int sum = list.size();
        long startCount = list.stream().filter(vehicle -> vehicle.getEnableState().equals(VehicleEnableStateType.START)).count();
        long stopCount = list.stream().filter(vehicle -> vehicle.getEnableState().equals(VehicleEnableStateType.STOP)).count();
        Page<Vehicle> vehiclePage = vehicleService.pageQueryList(pageQuery);
        PageResult<Vehicle> result = new PageResult<>((int) vehiclePage.getTotal(), vehiclePage.getRecords());
        VehicleQueryResp resp = VehicleQueryResp.builder().sum(sum).startCount(startCount).stopCount(stopCount).pageResul(result).build();
        log.info("vehicle pageQuery: [ {} ]", JSONUtil.toJsonStr(resp));
        return RestResponse.ok(resp);
    }

    @ApiOperation(value = "增加车辆信息")
    @PostMapping("/add")
    public RestResponse addVehicle(@RequestBody @Validated VehicleAddReq vehicleReq) {
        Vehicle vehicle = VehicleConverter.INSTANCE.VehicleAddReq(vehicleReq);
        boolean saveResult = vehicleService.saveVehicleInfo(vehicle);
        log.info("update vehicle req:[ {}],save result:[ {} ]", JSONUtil.toJsonStr(vehicle), saveResult);
        return RestResponse.OK_VOID;
    }

    @ApiOperation(value = "修改车辆信息")
    @PostMapping("/update")
    public RestResponse updateVehicle(@RequestBody @Validated VehicleUpdateReq vehicleReq) {
        Vehicle vehicle = VehicleConverter.INSTANCE.VehicleUpdateReq(vehicleReq);
        boolean result = vehicleService.updateVehicleInfo(vehicle);
        log.info("update vehicle info : [ {} ], update result :[ {} ]", JSONUtil.toJsonStr(vehicleReq), result);
        return RestResponse.OK_VOID;
    }

    @ApiOperation(value = "删除车辆")
    @DeleteMapping("/{id}")
    public RestResponse delVehicle(@PathVariable("id") Long id) {
        boolean result = vehicleService.delVehicle(id);
        return RestResponse.OK_VOID;
    }

    @ApiOperation(value = "查询不同任务类型小车数量")
    @PostMapping("/getVehicleNum")
    public RestResponse getVehicleNum(@RequestBody VehicleNumQueryReq vehicleNumQueryReq) {
        VehicleNumDto result = vehicleService.getVehicleNum(vehicleNumQueryReq.getDeviceType(), vehicleNumQueryReq.getVehicleState());
        return RestResponse.ok(result);
    }
}
