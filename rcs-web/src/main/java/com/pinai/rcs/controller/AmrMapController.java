package com.pinai.rcs.controller;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.AMRMapPageQuery;
import com.pinai.rcs.constant.MapResponseCode;
import com.pinai.rcs.converter.AmrMapConverter;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.service.AmrMapService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/amrMap")
@Api(value = "amr地图管理", tags = "amr地图管理")
@Slf4j
public class AmrMapController {
    @Autowired
    private AmrMapService amrMapService;

    @ApiOperation(value = "创建地图")
    @PostMapping("/createMap")
    @ResponseBody
    public RestResponse createMap(@RequestBody @Validated AmrMapAddReq amrMapAddReq){
        AmrMap amrMap = AmrMapConverter.INSTANCE.AMARToAmrMap(amrMapAddReq);
        return amrMapService.createMap(amrMap);
    }

    @ApiOperation(value = "保存地图背景图")
    @PostMapping("/saveImage")
    @ResponseBody
    public RestResponse saveImage(@RequestParam("amrMapId") Long amrMapId,@RequestPart("file") MultipartFile[] image){
        try{
            if(image.length <= 0){
                log.error("未上传文件");
                return RestResponse.fail(MapResponseCode.NO_PICTURE_INFO);
            }
            //限制文件大小
            if(image[0].getSize() / 1048576 > 15){
                log.error("文件过大");
                return RestResponse.fail(MapResponseCode.FILE_TOO_LARGE);
            }
            UpdateWrapper<AmrMap> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",8);
            AmrMap amrMap = new AmrMap();
            amrMap.setImage(image[0].getBytes());
            if(amrMapService.update(amrMap,updateWrapper)){
                return RestResponse.OK_VOID;
            }
            return RestResponse.fail(MapResponseCode.IMAGE_SAVE_FAIL);
        }catch (IOException e){
            log.error("AMR背景图保存失败");
            return RestResponse.fail(MapResponseCode.IMAGE_SAVE_FAIL);
        }
    }

    @ApiOperation(value = "获取地图数据")
    @PostMapping("/getAmrMap")
    @ResponseBody
    public RestResponse getAmrMap(){
        return RestResponse.ok(amrMapService.getEnableMap());
    }

    @ApiOperation(value = "地图管理页面初始化")
    @PostMapping("/initialization")
    @ResponseBody
    public RestResponse selectList(@RequestBody @Validated AMRMapPageQuery amrMapPageQuery){
        return RestResponse.ok(amrMapService.initialization(amrMapPageQuery));
    }

    @ApiOperation(value = "启用/禁用/删除地图")
    @PostMapping("/updateMap")
    @ResponseBody
    public RestResponse update(@RequestBody @Validated AmrMapUpdateReq amrMapUpdateReq){
        return amrMapService.updateMap(amrMapUpdateReq);
    }

    @ApiOperation(value = "amr重定位")
    @PostMapping("/amrRelocation")
    @ResponseBody
    public RestResponse amrRelocation(@RequestBody @Validated AmrRelocationReq amrRelocationReq){
        return amrMapService.amrRelocation(amrRelocationReq);
    }
}
