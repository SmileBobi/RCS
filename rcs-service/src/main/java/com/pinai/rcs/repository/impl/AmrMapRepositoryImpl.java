package com.pinai.rcs.repository.impl;

import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.mapper.AmrMapMapper;
import com.pinai.rcs.mapper.AmrPointMapper;
import com.pinai.rcs.repository.AmrMapRepository;
import com.pinai.rcs.repository.AmrPointRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class AmrMapRepositoryImpl implements AmrMapRepository {

    @Resource
    private AmrMapMapper amrMapMapper;

    @Override
    public List<AmrMap> allAmrMap() {
        return amrMapMapper.selectList(null);
    }

    @Override
    public AmrMap getAmrMapByMapId(Long mapID) {
        return amrMapMapper.selectById(mapID);
    }
}
