package com.pinai.rcs.controller;

import com.alibaba.fastjson.JSON;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.MapSetUpResponseCode;
import com.pinai.rcs.converter.EnclosureConverter;
import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.entity.req.EnclosureAddReq;
import com.pinai.rcs.entity.req.EnclosureUpdateReq;
import com.pinai.rcs.entity.resp.AMREnclosureQueryResp;
import com.pinai.rcs.service.AmrEnclosureService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enclosure")
@Api(value = "amr围栏管理", tags = "amr围栏管理")
@Slf4j
public class AmrEnclosureController {

    @Autowired
    private AmrEnclosureService amrEnclosureService;

    @ApiOperation(value = "查询围栏信息")
    @GetMapping("/selectList/{mapId}")
    @ResponseBody
    public RestResponse getData(@PathVariable("mapId") Long mapId){
        return RestResponse.ok(amrEnclosureService.getData(mapId));
    }

    @ApiOperation(value = "添加围栏")
    @PostMapping("/add")
    @ResponseBody
    public RestResponse addEnclosure(@RequestBody @Validated EnclosureAddReq enclosureAddReq){
        String points = JSON.toJSONString(enclosureAddReq.getPoints());
        AmrEnclosure enclosure = new AmrEnclosure();
        enclosure.setMapId(enclosureAddReq.getMapId());
        enclosure.setName(enclosureAddReq.getName());
        enclosure.setPoints(points);
        return amrEnclosureService.addEnclosure(enclosure);
    }

    @ApiOperation(value = "删除围栏")
    @GetMapping("/del/{id}")
    @ResponseBody
    public RestResponse delEnclosure(@PathVariable("id") Long id){
        boolean result = amrEnclosureService.removeById(id);
        if(result){
            return RestResponse.OK_VOID;
        }else {
            return RestResponse.fail(MapSetUpResponseCode.ENCLOSURE_DEL_FAIL);
        }
    }

    @ApiOperation(value = "修改围栏")
    @PostMapping("/update")
    @ResponseBody
    public RestResponse updateEnclosure(@RequestBody @Validated EnclosureUpdateReq enclosureUpdateReq){
        String points = JSON.toJSONString(enclosureUpdateReq.getPointList());
        AmrEnclosure enclosure = EnclosureConverter.INSTANCE.EURToEnclosure(enclosureUpdateReq);
        enclosure.setPoints(points);
        boolean result = amrEnclosureService.updateById(enclosure);
        if(result){
            return RestResponse.OK_VOID;
        }else {
            return RestResponse.fail(MapSetUpResponseCode.ENCLOSURE_UPDATE_FAIL);
        }
    }
}
