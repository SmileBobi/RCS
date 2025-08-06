package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.mapper.WarehouseMapMapper;
import com.pinai.rcs.repository.WarehouseMapRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
public class WarehouseMapRepositoryImpl extends ServiceImpl<WarehouseMapMapper, WarehouseMap> implements WarehouseMapRepository {

    @Resource
    private WarehouseMapMapper warehouseMapMapper;

    @Override
    public WarehouseMap getCurUsedMap() {
        LambdaQueryWrapper<WarehouseMap> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(WarehouseMap::getStatus, "00");
        return warehouseMapMapper.selectOne(queryWrapper);
    }

}
