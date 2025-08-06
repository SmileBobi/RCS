package com.pinai.rcs.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.page.WarehouseMapPageQuery;
import com.pinai.rcs.constant.MapResponseCode;
import com.pinai.rcs.constant.PointStateEnum;
import com.pinai.rcs.constant.PointTypeEnum;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.req.WarehouseMapUpdateReq;
import com.pinai.rcs.entity.resp.MapQueryResp;
import com.pinai.rcs.helper.PointHelper;
import com.pinai.rcs.mapper.WarehouseMapMapper;
import com.pinai.rcs.service.PointService;
import com.pinai.rcs.service.WarehouseMapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class WarehouseMapServiceImpl extends ServiceImpl<WarehouseMapMapper, WarehouseMap> implements WarehouseMapService {

    @Autowired
    private PointService pointService;

    @Override
    public RestResponse updateMap(WarehouseMapUpdateReq wMUReq) {
        WarehouseMap warehouseMap = new WarehouseMap();
        warehouseMap.setId(wMUReq.getId());
        if(wMUReq.getType() == 1){//启用/禁用
            warehouseMap.setStatus(wMUReq.getStatus());
        }else if(wMUReq.getType() == 2){//删除地图
            warehouseMap.setDeleteFlag(wMUReq.getDeleteFlag());
        }

        if(baseMapper.updateById(warehouseMap) > 0){
            return RestResponse.OK_VOID;
        }

        return RestResponse.FAIL_SERVER_ERROR;
    }

    @Override
    @Transactional
    public RestResponse createMap(WarehouseMap warehouseMap) {
        //地图名重复
        if(isExistByName(warehouseMap.getName())){
            return RestResponse.fail(MapResponseCode.MAP_NAME_EXIST);
        }

        //当前地图的真实原点坐标x(mm)
        warehouseMap.setHouseOriginX(PointHelper.HouseOriginX);
        //当前地图的真实原点坐标y(mm)
        warehouseMap.setHouseOriginY(PointHelper.HouseOriginY);

        int insert = baseMapper.insert(warehouseMap);

        //创建坐标点
        Boolean aBoolean = savePoint(warehouseMap.getName());

        if(insert > 0 && aBoolean){
            return RestResponse.OK_VOID;
        }

        return RestResponse.FAIL_SERVER_ERROR;
    }

    @Override
    public Boolean isExistByName(String name) {
        LambdaQueryWrapper<WarehouseMap> enableWrapper=new LambdaQueryWrapper();
        enableWrapper.eq(WarehouseMap::getName,name);
        WarehouseMap warehouseMap = baseMapper.selectOne(enableWrapper);
        if(warehouseMap != null){
            return true;
        }else {
            return false;
        }
    }

    /**
     * 创建坐标点
     * @param name
     * @return
     */
    public Boolean savePoint(String name) {
        //地图id
        //运行地图数量
        LambdaQueryWrapper<WarehouseMap> enableWrapper=new LambdaQueryWrapper();
        enableWrapper.eq(WarehouseMap::getName,name);
        WarehouseMap warehouseMap = baseMapper.selectOne(enableWrapper);

        //单元格长度
        Integer length = warehouseMap.getLength();
        //单元格宽度
        Integer width = warehouseMap.getWidth();
        //行数
        Integer lineNumber = warehouseMap.getLineNumber();
        //列数
        Integer columnNumber = warehouseMap.getColumnNumber();
        //仓库实际单元格长度
        Integer houseLength = warehouseMap.getHouseLength();
        //仓库实际单元格宽度
        Integer houseWidth = warehouseMap.getHouseWidth();

        Integer houseOriginY = warehouseMap.getHouseOriginY();
        Integer houseOriginX = warehouseMap.getHouseOriginX();

        Long mapId = warehouseMap.getId();

        List<PointDO> points = new ArrayList<>();
        PointDO point;
        for(int i=0;i<columnNumber;i++){
            for(int j=0;j<lineNumber;j++){
                point = new PointDO();
                Integer x = i * length;
                Integer y = j * width;

                Integer houseX = houseOriginX +  i * houseLength;
                Integer houseY = houseOriginY +  j * houseWidth;

                point.setMapId(mapId);
                point.setX(x);
                point.setY(y);
                point.setLength(length);
                point.setWidth(width);
                point.setHouseX(houseX);
                point.setHouseY(houseY);
                //默认AGV单元格

                point.setType(PointTypeEnum.ROAD.getType());
                point.setState(PointStateEnum.FREE.getState());

                points.add(point);
            }
        }

        return pointService.saveBatch(points);
    }

    @Override
    public WarehouseMap getEnableMap() {
        LambdaQueryWrapper<WarehouseMap> queryWrapper=new LambdaQueryWrapper();
        queryWrapper.eq(WarehouseMap::getStatus,"00");
        queryWrapper.eq(WarehouseMap::getDeleteFlag,"01");
        WarehouseMap warehouseMap = baseMapper.selectOne(queryWrapper);
        return warehouseMap;
    }

    @Override
    public MapQueryResp initialization(WarehouseMapPageQuery warehouseMapPageQuery) {
        MapQueryResp result = new MapQueryResp();
        //运行地图数量
        LambdaQueryWrapper<WarehouseMap> enableWrapper=new LambdaQueryWrapper();
        enableWrapper.eq(WarehouseMap::getStatus,"00");
        enableWrapper.eq(WarehouseMap::getDeleteFlag,"01");
        Integer enableNum = baseMapper.selectCount(enableWrapper);
        result.setEnableNum(enableNum);

        //非运行地图数量
        LambdaQueryWrapper<WarehouseMap> disableWrapper=new LambdaQueryWrapper();
        disableWrapper.eq(WarehouseMap::getStatus,"01");
        disableWrapper.eq(WarehouseMap::getDeleteFlag,"01");
        Integer disableNum = baseMapper.selectCount(disableWrapper);
        result.setDisableNum(disableNum);

        //获取地图数据
        Page<WarehouseMap> page = pageQueryList(warehouseMapPageQuery);
        PageResult<WarehouseMap> mapPageResult = new PageResult<>((int) page.getTotal(), page.getRecords());
        result.setMapPageResult(mapPageResult);

        return result;
    }

    @Override
    public Page<WarehouseMap> pageQueryList(WarehouseMapPageQuery pageQuery) {
        Page<WarehouseMap> page = new Page<>(pageQuery.getPage().getPageNo(), pageQuery.getPage().getPageSize());
        QueryWrapper<WarehouseMap> wrapper = new QueryWrapper<>();
        wrapper.eq("delete_flag","01");
        LambdaQueryWrapper<WarehouseMap> lambda = wrapper.lambda();

        //地图名称
        if (StrUtil.isNotBlank(pageQuery.getName())) {
            lambda.like(WarehouseMap::getName, pageQuery.getName());
        }

        //地图编号
        if (StrUtil.isNotBlank(pageQuery.getMapCode())) {
            lambda.eq(WarehouseMap::getMapCode, pageQuery.getMapCode());
        }

        //地图状态
        if (StrUtil.isNotBlank(pageQuery.getStatus())) {
            lambda.eq(WarehouseMap::getStatus, pageQuery.getStatus());
        }

        return page(page, wrapper);
    }
}
