package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.page.VehiclePageQuery;
import com.pinai.rcs.constant.VehicleEnableStateType;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.mapper.VehicleCurrentMapper;
import com.pinai.rcs.service.VehicleCurrentService;
import com.pinai.rcs.service.VehicleService;
import com.pinai.rcs.service.WebSocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class VehicleCurrentServiceImpl extends ServiceImpl<VehicleCurrentMapper, VehicleCurrent> implements VehicleCurrentService {

    @Autowired
    private VehicleService vehicleService;

    @Resource
    private VehicleCurrentMapper vehicleCurrentMapper;

    @Override
    public VehicleCurrent getVehicleCurrentInfo(String vehicleId) {
        LambdaQueryWrapper<VehicleCurrent> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(VehicleCurrent::getVehicleId, vehicleId);
        return vehicleCurrentMapper.selectOne(wrapper);
    }

    @Override
    public void setVehicleCurrentInfo(VehicleCurrent current) {
        VehicleCurrent vehicleCurrent = baseMapper.selectById(current.getVehicleId());
        if (null != vehicleCurrent) {
            updateById(current);
        } else {
            save(current);
        }
    }

    @Override
    public Page<VehicleCurrent> getVehiclePageList(VehiclePageQuery pageQuery) {
        Page<VehicleCurrent> page = new Page<>(pageQuery.getPage().getPageNo(), pageQuery.getPage().getPageSize());
        QueryWrapper<VehicleCurrent> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<VehicleCurrent> lambda = wrapper.lambda();
        if (StrUtil.isNotBlank(pageQuery.getVehicleId())) {
            lambda.eq(VehicleCurrent::getVehicleId, pageQuery.getVehicleId());
        }
        if (StrUtil.isNotBlank(pageQuery.getState())) {
            lambda.eq(VehicleCurrent::getState, pageQuery.getState());
        }
        return page(page, wrapper);
    }

    @Override
    public List<VehicleCurrent> getVehicleCurrentChargerList(List<String> vehicleIds) {
        LambdaQueryWrapper<VehicleCurrent> wrapper = Wrappers.lambdaQuery();
        wrapper.in(CollUtil.isNotEmpty(vehicleIds), VehicleCurrent::getVehicleId, vehicleIds);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void delVehicleCurrentInfo() {
        baseMapper.delAllVehicleCurrentInfo();
    }
}
