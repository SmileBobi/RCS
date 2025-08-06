package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.mapper.AmrEnclosureMapper;
import com.pinai.rcs.repository.AmrEnclosureRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class AmrEnclosureRepositoryImpl implements AmrEnclosureRepository {
    @Resource
    private AmrEnclosureMapper enclosureMapper;

    @Override
    public List<AmrEnclosure> getEnclosureListByMapId(Long mapId) {
        LambdaQueryWrapper<AmrEnclosure> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(AmrEnclosure::getMapId, mapId);
        return enclosureMapper.selectList(wrapper);
    }
}
