package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.MapSetUpResponseCode;
import com.pinai.rcs.converter.AmrFixedPointConverter;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.req.CanvasToSlamReq;
import com.pinai.rcs.entity.req.FixedPointAddReq;
import com.pinai.rcs.entity.req.FixedPointUpdateReq;
import com.pinai.rcs.service.AmrPointService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/amrPoint")
@Api(value = "amr固定点管理", tags = "amr固定点管理")
@Slf4j
public class AmrPointController {

    @Autowired
    private AmrPointService amrPointService;

    @ApiOperation(value = "查询所有点信息")
    @GetMapping("/selectList/{mapId}")
    @ResponseBody
    public RestResponse getData(@PathVariable("mapId") Long mapId){
        List<AmrPoint> result = amrPointService.getData(mapId);
        return RestResponse.ok(result);
    }

    @ApiOperation(value = "添加固定点")
    @PostMapping("/add")
    @ResponseBody
    public RestResponse addFixedPoint(@RequestBody @Validated FixedPointAddReq fixedPointAddReq){
        AmrPoint amrFixedPoint = AmrFixedPointConverter.INSTANCE.FPARToFixedPoint(fixedPointAddReq);
        return amrPointService.addFixedPoint(amrFixedPoint);
    }

    @ApiOperation(value = "修改固定点")
    @PostMapping("/update")
    @ResponseBody
    public RestResponse updateFixedPoint(@RequestBody @Validated FixedPointUpdateReq fixedPointUpdateReq){
        AmrPoint amrPoint = AmrFixedPointConverter.INSTANCE.FPURToLinePath(fixedPointUpdateReq);
        return amrPointService.updateFixedPoint(amrPoint);
    }

    @ApiOperation(value = "删除固定点")
    @GetMapping("/del/{id}")
    @ResponseBody
    public RestResponse delFixedPoint(@PathVariable("id") Long id){
        boolean result = amrPointService.removeById(id);
        if(result){
            return RestResponse.OK_VOID;
        }

        return RestResponse.fail(MapSetUpResponseCode.FIXEDPOINT_DEL_FAIL);
    }

    @ApiOperation(value = "canvas点转slam点")
    @PostMapping("/canvasPointToSlamPoint")
    @ResponseBody
    public RestResponse canvasPointToSlamPoint(@RequestBody @Validated CanvasToSlamReq canvasToSlamReq){
        return amrPointService.canvasPointToSlamPoint(canvasToSlamReq);
    }
}
