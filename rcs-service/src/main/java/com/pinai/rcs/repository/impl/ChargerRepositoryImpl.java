package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.Charger;
import com.pinai.rcs.mapper.AgvChargerMapper;
import com.pinai.rcs.repository.ChargerRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

@Repository
public class ChargerRepositoryImpl implements ChargerRepository {

    @Resource
    private AgvChargerMapper agvChargerMapper;

    @Override
    public Charger getChargerByPointId(Long pointId) {
        LambdaQueryWrapper<Charger> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Charger::getPointId, pointId);
        return agvChargerMapper.selectOne(wrapper);
    }
}
