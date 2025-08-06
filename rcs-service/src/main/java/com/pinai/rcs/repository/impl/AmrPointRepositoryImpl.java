package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.constant.PointTypeEnum;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.mapper.AmrPointMapper;
import com.pinai.rcs.repository.AmrPointRepository;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class AmrPointRepositoryImpl implements AmrPointRepository {
    @Resource
    private AmrPointMapper amrPointMapper;

    @Override
    public AmrPoint getPointById(Long id) {
        return amrPointMapper.selectById(id);
    }

    @Override
    public AmrPoint getPointByPointName(String pointName) {
        LambdaQueryWrapper<AmrPoint> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AmrPoint::getName, pointName);
        return amrPointMapper.selectOne(wrapper);
    }

    @Override
    public List<AmrPoint> listByType(String pointType) {
        LambdaQueryWrapper<AmrPoint> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AmrPoint::getType, pointType);
        return amrPointMapper.selectList(wrapper);
    }

    @Override
    public List<AmrPoint> getChargerPointList() {
        LambdaQueryWrapper<AmrPoint> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AmrPoint::getType, PointTypeEnum.AMR_CHARGE.getType());
        return amrPointMapper.selectList(wrapper);
    }
}
