package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.mapper.VehicleCurrentMapper;
import com.pinai.rcs.repository.VehicleCurrentRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class VehicleCurrentRepositoryImpl implements VehicleCurrentRepository {

    @Resource
    private VehicleCurrentMapper vehicleCurrentMapper;

    @Override
    public VehicleCurrent getVehicleCurrentInfoById(String vehicleId) {
        LambdaQueryWrapper<VehicleCurrent> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(VehicleCurrent::getVehicleId, vehicleId);
        return vehicleCurrentMapper.selectOne(wrapper);
    }

    @Override
    public List<VehicleCurrent> getVehicleCurrentInfo(List<String> vehicleIds) {
        LambdaQueryWrapper<VehicleCurrent> wrapper = Wrappers.lambdaQuery();
        wrapper.in(VehicleCurrent::getVehicleId, vehicleIds);
        return vehicleCurrentMapper.selectList(wrapper);
    }

    @Override
    public List<VehicleCurrent> getAllVehicle() {
        return vehicleCurrentMapper.selectList(null);
    }
}
