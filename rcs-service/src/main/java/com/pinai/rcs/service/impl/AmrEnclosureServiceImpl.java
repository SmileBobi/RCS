package com.pinai.rcs.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.MapSetUpResponseCode;
import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.dto.SlamToCanvasPointInfo;
import com.pinai.rcs.entity.resp.AMREnclosureQueryResp;
import com.pinai.rcs.mapper.AmrEnclosureMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.service.AmrEnclosureService;
import com.pinai.rcs.service.AmrMapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class AmrEnclosureServiceImpl extends ServiceImpl<AmrEnclosureMapper, AmrEnclosure> implements AmrEnclosureService {
    @Autowired
    private AmrMapService amrMapService;
    
    @Override
    public AMREnclosureQueryResp getData(Long mapId) {
        LambdaQueryWrapper<AmrEnclosure> wrapper = new LambdaQueryWrapper();
        wrapper.eq(AmrEnclosure::getMapId,mapId);
        List<AmrEnclosure> enclosureList = baseMapper.selectList(wrapper);
        AMREnclosureQueryResp amrEnclosureQueryResp = new AMREnclosureQueryResp();
        amrEnclosureQueryResp.setEnclosures(enclosureList);
        List<List<Coordinate>> coordinates = new ArrayList<>();

        //slam点转canvas点
        SlamToCanvasPointInfo slamToCanvasPointInfo = new SlamToCanvasPointInfo();
        AmrMap amrEnableMap = amrMapService.getById(mapId);
        slamToCanvasPointInfo.setProportion(amrEnableMap.getHouseWidth()/ Double.valueOf(amrEnableMap.getLength()));
        slamToCanvasPointInfo.setOriginActualX(amrEnableMap.getActualX());
        slamToCanvasPointInfo.setOriginActualY(amrEnableMap.getActualY());
        slamToCanvasPointInfo.setOriginSlamX(amrEnableMap.getSlamX());
        slamToCanvasPointInfo.setOriginSlamY(amrEnableMap.getSlamY());

        for(AmrEnclosure a: enclosureList ){
            List<Coordinate> cList = JSON.parseArray(a.getPoints(),Coordinate.class);
            List<Coordinate> list = new ArrayList<>();
            for(Coordinate c : cList){
                slamToCanvasPointInfo.setSlamX(c.getX());
                slamToCanvasPointInfo.setSlamY(c.getY());
                Coordinate coordinate = amrMapService.slamPointToCanvasPoint(slamToCanvasPointInfo);
                list.add(coordinate);
            }
            coordinates.add(list);
        }
        amrEnclosureQueryResp.setCanvasEnclosures(coordinates);
        return amrEnclosureQueryResp;
    }

    @Override
    public RestResponse addEnclosure(AmrEnclosure enclosure) {
        //判断围栏名是否重复
        LambdaQueryWrapper<AmrEnclosure> wrapper = new LambdaQueryWrapper();
        wrapper.eq(AmrEnclosure::getMapId,enclosure.getMapId());
        wrapper.eq(AmrEnclosure::getName,enclosure.getName());
        AmrEnclosure nameResult = baseMapper.selectOne(wrapper);
        if(nameResult != null){
            log.error("创建围栏失败，围栏名称重复");
            return RestResponse.fail(MapSetUpResponseCode.ENCLOSURE_NAME_EXIST);
        }
        //保存数据
        baseMapper.insert(enclosure);
        return RestResponse.OK_VOID;
    }
}
