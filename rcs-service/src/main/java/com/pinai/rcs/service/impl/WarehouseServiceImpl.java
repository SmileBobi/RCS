package com.pinai.rcs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.Warehouse;
import com.pinai.rcs.mapper.WarehouseMapper;
import com.pinai.rcs.service.WarehouseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class WarehouseServiceImpl extends ServiceImpl<WarehouseMapper, Warehouse> implements WarehouseService {


    /**
     * 获取所有仓库
     * @return
     */
    @Override
    public List<Warehouse> getAllWarehouse() {
        QueryWrapper<Warehouse> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("del_flag",1);
        return baseMapper.selectList(queryWrapper);
    }
}
