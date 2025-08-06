package com.pinai.rcs.repository.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.cache.*;
import com.google.common.util.concurrent.ListenableFuture;
import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.mapper.PointMapper;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.PointRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@Slf4j
public class PointRepositoryImpl implements PointRepository {

    @Resource
    private PointMapper pointMapper;

    @Override
    public List<PointDO> getPoints(Long mapId) {
        LambdaQueryWrapper<PointDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PointDO::getMapId, mapId);
        wrapper.ne(PointDO::getState,04);
        return pointMapper.selectList(wrapper);
    }

    @Override
    public PointDO getPointById(Long pointId) {
        return pointMapper.selectById(pointId);
    }

    @Override
    public PointDO getPointByHouseInfo(Long mapId, Integer houseX, Integer houseY) {
        LambdaQueryWrapper<PointDO> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(PointDO::getMapId, mapId);
        queryWrapper.eq(PointDO::getHouseX, houseX);
        queryWrapper.eq(PointDO::getHouseY, houseY);
        return pointMapper.selectOne(queryWrapper);
    }

    @Override
    public List<PointDO> getPointsByType(Long mapId, String pointType) {
        LambdaQueryWrapper<PointDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PointDO::getMapId, mapId);
        wrapper.eq(PointDO::getType, pointType);
        return pointMapper.selectList(wrapper);
    }
}
