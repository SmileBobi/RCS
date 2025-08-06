package com.pinai.rcs.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.MapSetUpResponseCode;
import com.pinai.rcs.constant.MapResponseCode;
import com.pinai.rcs.constant.PointTypeEnum;
import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.dto.CanvasToSlamPointInfo;
import com.pinai.rcs.entity.dto.SlamToCanvasPointInfo;
import com.pinai.rcs.entity.req.CanvasToSlamReq;
import com.pinai.rcs.entity.resp.AMREnclosureQueryResp;
import com.pinai.rcs.mapper.AmrPointMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.service.AmrMapService;
import com.pinai.rcs.service.AmrPointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

@Service
public class AmrPointServiceImpl extends ServiceImpl<AmrPointMapper, AmrPoint> implements AmrPointService {
    @Autowired
    private AmrMapService amrMapService;

    @Override
    public List<AmrPoint> getData(Long mapId) {
        QueryWrapper<AmrPoint> wrapper = new QueryWrapper();
        wrapper.eq("map_id", mapId);
        List<AmrPoint> fixedPointList = baseMapper.selectList(wrapper);
        return fixedPointList;
    }

    @Override
    public RestResponse addFixedPoint(AmrPoint amrFixedPoint) {
        //判断围栏名是否重复
        QueryWrapper<AmrPoint> wrapper = new QueryWrapper();
        wrapper.eq("map_id", amrFixedPoint.getMapId());
        wrapper.eq("name", amrFixedPoint.getName());
        AmrPoint nameResult = baseMapper.selectOne(wrapper);
        if (nameResult != null) {
            log.error("创建固定点失败，固定点名重复");
            return RestResponse.fail(MapSetUpResponseCode.FIXEDPOINT_NAME_EXIST);
        }

        //保存数据
        baseMapper.insert(amrFixedPoint);
        return RestResponse.OK_VOID;
    }

    @Override
    public RestResponse updateFixedPoint(AmrPoint amrPoint) {
        int result = baseMapper.updateById(amrPoint);
        if (result > 0) {
            return RestResponse.OK_VOID;
        }

        return RestResponse.fail(MapSetUpResponseCode.FIXEDPOINT_UPDATE_FAIL);
    }

    @Override
    public List<AmrPoint> getChargingPointList() {
        LambdaQueryWrapper<AmrPoint> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AmrPoint::getType, PointTypeEnum.AMR_CHARGE.getType());
        return list(wrapper);
    }

    @Override
    public RestResponse canvasPointToSlamPoint(CanvasToSlamReq canvasToSlamReq) {
        //canvas点转slam点
        CanvasToSlamPointInfo canvasToSlamPointInfo = new CanvasToSlamPointInfo();
        AmrMap amrEnableMap = amrMapService.getById(canvasToSlamReq.getMapId());
        if(amrEnableMap != null){
            canvasToSlamPointInfo.setProportion(amrEnableMap.getHouseWidth()/ Double.valueOf(amrEnableMap.getLength()));
            canvasToSlamPointInfo.setOriginActualX(amrEnableMap.getActualX());
            canvasToSlamPointInfo.setOriginActualY(amrEnableMap.getActualY());
            canvasToSlamPointInfo.setOriginSlamX(amrEnableMap.getSlamX());
            canvasToSlamPointInfo.setOriginSlamY(amrEnableMap.getSlamY());
            canvasToSlamPointInfo.setCanvasX(canvasToSlamReq.getX());
            canvasToSlamPointInfo.setCanvasY(canvasToSlamReq.getY());
            Coordinate coordinate = amrMapService.canvasPointToSlamPoint(canvasToSlamPointInfo);
            return RestResponse.ok(coordinate);
        }

        return RestResponse.fail(MapResponseCode.MAP_NOT_EXISTS);
    }
}
