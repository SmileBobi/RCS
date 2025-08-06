package com.pinai.rcs.controller;

import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.CommonResponseCode;
import com.pinai.rcs.constant.ChargingStateTypeEnum;
import com.pinai.rcs.converter.ChargerConverter;
import com.pinai.rcs.entity.db.Charger;
import com.pinai.rcs.entity.dto.ChargerMapInfoDto;
import com.pinai.rcs.entity.req.ChargerReq;
import com.pinai.rcs.entity.req.ChargerStateReq;
import com.pinai.rcs.entity.resp.ChargerQueryResp;
import com.pinai.rcs.service.ChargerService;
import com.pinai.rcs.service.netty.service.VehicleCorrelationManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 车辆充电桩
 *
 * @author pinai
 * @date 2021/11/05
 */
@RestController
@RequestMapping("/charger")
@Api(value = "车辆充电桩", tags = "车辆充电桩")
@Slf4j
public class ChargerController implements Serializable {

    @Autowired
    private ChargerService chargerService;

    @Autowired
    private VehicleCorrelationManageService manageService;


    @ApiOperation(value = "充电桩信息列表")
    @GetMapping("/list")
    public RestResponse list() {
        List<Charger> list = chargerService.list();
        //不是禁用或报废状态都是启动中
        int startCount = list.stream().filter(charger -> (!charger.getState().equals(ChargingStateTypeEnum.SHUTDOWN.getStateType())) || (!charger.getState().equals(ChargingStateTypeEnum.SCRAP.getStateType()))).collect(Collectors.toList()).size();
        int stopCount = list.stream().filter(charger -> charger.getState().equals(ChargingStateTypeEnum.SHUTDOWN.getStateType())).collect(Collectors.toList()).size();
        ChargerQueryResp build = ChargerQueryResp.builder().list(list).sum(list.size()).startCount(startCount).stopCount(stopCount).build();
        return RestResponse.ok(build);
    }

    @ApiOperation(value = "获取AMR地图的充电点")
    @GetMapping("/amrMapChargerPoint")
    public RestResponse getAmrMapChargerPoint() {
        List<ChargerMapInfoDto> qrCodeList = manageService.getAmrMapChargerPoint();
        return RestResponse.ok(qrCodeList);
    }

    @ApiOperation(value = "获取AMR地图的充电点")
    @GetMapping("/agvMapChargerPoint")
    public RestResponse getAgvMapChargerPoint() {
        List<ChargerMapInfoDto> qrCodeList = manageService.getAgvMapChargerPoint();
        return RestResponse.ok(qrCodeList);
    }

    @ApiOperation(value = "修改充电桩状态")
    @PostMapping("/updateState")
    public RestResponse updateState(@RequestBody @Validated ChargerStateReq stateReq) {
        Charger charger = ChargerConverter.INSTANCE.chargerStateReq(stateReq);
        chargerService.updateState(charger);
        return RestResponse.OK_VOID;
    }

    @ApiOperation("新增充电桩")
    @PostMapping("add")
    public RestResponse addCharger(@RequestBody @Validated ChargerReq chargerReq) {
        Charger charger = ChargerConverter.INSTANCE.chargerAddReq(chargerReq);
        boolean result = chargerService.saveCharger(charger);
        if (result) {
            log.info("save charger req :[ {} ],save result: [ {} ]", JSONUtil.toJsonStr(charger), result);
            return RestResponse.OK_VOID;
        }
        return RestResponse.FAIL_SERVER_ERROR;
    }

    @ApiOperation("修改充电桩")
    @PostMapping("update")
    public RestResponse updateCharger(@RequestBody @Validated ChargerReq chargerReq) {
        Charger charger = ChargerConverter.INSTANCE.chargerAddReq(chargerReq);
        if (charger.getId() == null) {
            return RestResponse.fail(CommonResponseCode.ILLEGAL_ARGUMENT, "充电桩ID为空！");
        }
        boolean result = chargerService.updateCharger(charger);
        if (result) {
            log.info("update charger req :[ {} ],update result: [ {} ]", JSONUtil.toJsonStr(charger), true);
            return RestResponse.OK_VOID;
        }
        return RestResponse.FAIL_SERVER_ERROR;
    }


    @ApiOperation("删除充电桩")
    @DeleteMapping("/{id}")
    public RestResponse deleteCharger(@PathVariable Long id) {
        boolean checkResult = chargerService.checkOperatingCondition(id);
        if (!checkResult) {
            return RestResponse.fail("当前充电桩不是【未启用】状态,不能删除！");
        }
        chargerService.removeById(id);
        return RestResponse.OK_VOID;
    }
}
