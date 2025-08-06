package com.pinai.rcs.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.AMRMapPageQuery;
import com.pinai.rcs.constant.MapResponseCode;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.dto.AmrMapChargingPointDto;
import com.pinai.rcs.entity.dto.CanvasToSlamPointInfo;
import com.pinai.rcs.entity.dto.SlamToCanvasPointInfo;
import com.pinai.rcs.entity.req.AmrMapUpdateReq;
import com.pinai.rcs.entity.req.AmrRelocationReq;
import com.pinai.rcs.entity.resp.AMRMapQueryResp;
import com.pinai.rcs.mapper.AmrMapMapper;
import com.pinai.rcs.mapper.AmrPointMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.service.AmrMapService;
import com.pinai.rcs.service.netty.service.VehicleAmrInstructionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AmrMapServiceImpl extends ServiceImpl<AmrMapMapper, AmrMap> implements AmrMapService {

    @Resource
    private AmrMapMapper amrMapMapper;

    @Resource
    private AmrPointMapper amrPointMapper;

    @Resource
    private VehicleAmrInstructionService vehicleAmrInstructionService;

    @Override
    public AmrMap getEnableMap() {
        QueryWrapper<AmrMap> queryWrapper = new QueryWrapper();
        queryWrapper.select("id", "name", "length", "width", "house_length", "house_width", "image").eq("status", "00");
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public AmrMap getAMREnableMap() {
        QueryWrapper<AmrMap> queryWrapper = new QueryWrapper();
        queryWrapper.select("id", "name", "length", "house_length", "house_width", "slam_x", "slam_y", "actual_x", "actual_y").eq("status", "00");
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public Boolean isExistByName(String name) {
        QueryWrapper<AmrMap> enableWrapper = new QueryWrapper();
        enableWrapper.eq("name", name);
        AmrMap amrMap = baseMapper.selectOne(enableWrapper);

        if (amrMap != null) {
            return true;
        }

        return false;
    }

    @Override
    public RestResponse createMap(AmrMap amrMap) {
        //地图名重复
        if (isExistByName(amrMap.getName())) {
            return RestResponse.fail(MapResponseCode.MAP_NAME_EXIST);
        }

        if (baseMapper.insert(amrMap) > 0) {
            return RestResponse.OK_VOID;
        }

        return RestResponse.fail(MapResponseCode.MAP_SAVE_FAIL);
    }

    @Override
    public Coordinate slamPointToCanvasPoint(SlamToCanvasPointInfo STCPInfo) {
        //slam坐标转实际坐标
        Integer actualX = STCPInfo.getSlamX() - STCPInfo.getOriginSlamX() + STCPInfo.getOriginActualX();
        Integer actualY = STCPInfo.getSlamY() - STCPInfo.getOriginSlamY() + STCPInfo.getOriginActualY();

        //实际坐标转canvas坐标（px）
        Integer x = new Double(actualX.doubleValue() / STCPInfo.getProportion()).intValue();
        Integer y = new Double(actualY.doubleValue() / STCPInfo.getProportion()).intValue();

        return new Coordinate(x, y);
    }

    @Override
    public Coordinate canvasPointToSlamPoint(CanvasToSlamPointInfo CTSPInfo) {
        //canvas坐标（px）转实际坐标
        Integer actualX = CTSPInfo.getCanvasX() * CTSPInfo.getProportion().intValue();
        Integer actualY = CTSPInfo.getCanvasY() * CTSPInfo.getProportion().intValue();

        //实际坐标转slam坐标
        Integer x = actualX + CTSPInfo.getOriginSlamX() - CTSPInfo.getOriginActualX();
        Integer y = actualY + CTSPInfo.getOriginSlamY() - CTSPInfo.getOriginActualY();

        return new Coordinate(x, y);
    }

    @Override
    public List<AmrMapChargingPointDto> amrMapChargingPoint() {
        List<AmrMapChargingPointDto> dto = new ArrayList<>();
        List<AmrMap> amrMaps = amrMapMapper.selectList(null);
        List<AmrPoint> amrPoints = amrPointMapper.selectList(null);
        amrMaps.stream().forEach(item -> {
            List<AmrPoint> points = amrPoints.stream().filter(point -> point.getMapId().equals(item.getId())).collect(Collectors.toList());
            AmrMapChargingPointDto build = AmrMapChargingPointDto.builder().id(item.getId()).name(item.getName()).children(points).build();
            dto.add(build);
        });
        return dto;
    }

    @Override
    public AMRMapQueryResp initialization(AMRMapPageQuery warehouseMapPageQuery) {
        AMRMapQueryResp result = new AMRMapQueryResp();
        //运行地图数量
        QueryWrapper<AmrMap> enableWrapper = new QueryWrapper();
        enableWrapper.eq("status", "00");
        Integer enableNum = baseMapper.selectCount(enableWrapper);
        result.setEnableNum(enableNum);

        //非运行地图数量
        QueryWrapper<AmrMap> disableWrapper = new QueryWrapper();
        disableWrapper.eq("status", "01");
        Integer disableNum = baseMapper.selectCount(disableWrapper);
        result.setDisableNum(disableNum);

        //获取地图数据
        Page<AmrMap> page = pageQueryList(warehouseMapPageQuery);
        PageResult<AmrMap> mapPageResult = new PageResult<>((int) page.getTotal(), page.getRecords());
        result.setMapPageResult(mapPageResult);

        return result;
    }

    @Override
    public Page<AmrMap> pageQueryList(AMRMapPageQuery pageQuery) {
        Page<AmrMap> page = new Page<>(pageQuery.getPage().getPageNo(), pageQuery.getPage().getPageSize());
        QueryWrapper<AmrMap> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<AmrMap> lambda = wrapper.lambda();

        //地图名称
        if (StrUtil.isNotBlank(pageQuery.getName())) {
            lambda.like(AmrMap::getName, pageQuery.getName());
        }


        //地图状态
        if (StrUtil.isNotBlank(pageQuery.getStatus())) {
            lambda.eq(AmrMap::getStatus, pageQuery.getStatus());
        }

        return page(page, wrapper);
    }

    @Override
    public RestResponse updateMap(AmrMapUpdateReq amrMapUpdateReq) {
        AmrMap amrMap = new AmrMap();
        amrMap.setId(amrMapUpdateReq.getId());
        if (amrMapUpdateReq.getType() == 1) {//启用/禁用
            amrMap.setStatus(amrMapUpdateReq.getStatus());
        }

        if (baseMapper.updateById(amrMap) > 0) {
            return RestResponse.OK_VOID;
        }

        return RestResponse.FAIL_SERVER_ERROR;
    }

    @Override
    public RestResponse amrRelocation(AmrRelocationReq amrRelocationReq) {
        boolean result = vehicleAmrInstructionService.relocation(amrRelocationReq.getAmrId(),amrRelocationReq.getTheta(),amrRelocationReq.getX(),amrRelocationReq.getY());
        if(result){
            return RestResponse.OK_VOID;
        }
        return RestResponse.fail(MapResponseCode.AMR_RELOCATION_FAIL);
    }
}