package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.VehicleEnableStateType;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.mapper.VehicleMapper;
import com.pinai.rcs.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class VehicleRepositoryImpl extends ServiceImpl<VehicleMapper, Vehicle> implements VehicleRepository {

    @Resource
    public VehicleMapper vehicleMapper;

    @Override
    public Vehicle getVehicleByVehicleId(String vehicleId) {
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Vehicle::getVehicleId, vehicleId);
        return vehicleMapper.selectOne(wrapper);
    }

    @Override
    public List<Vehicle> getIdleVehicleList() {
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Vehicle::getState, VehicleStateInfo.IDLE);
        wrapper.eq(Vehicle::getEnableState, VehicleEnableStateType.START);
        return vehicleMapper.selectList(wrapper);
    }

    @Override
    public List<Vehicle> getVehicleList() {
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        return vehicleMapper.selectList(wrapper);
    }

    @Override
    public List<Vehicle> getEnableVehicleList() {
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Vehicle::getEnableState, VehicleEnableStateType.START);
        return vehicleMapper.selectList(wrapper);
    }

    @Override
    public List<Vehicle> getAgvList() {
        LambdaQueryWrapper<Vehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Vehicle::getDeviceType, DeviceTypeEnum.AGV.getDeviceType());
        wrapper.eq(Vehicle::getEnableState, VehicleEnableStateType.START);
        return vehicleMapper.selectList(wrapper);
    }

    @Override
    public int assignTaskToVehicle(String vehicleId, String taskId) {
        LambdaUpdateWrapper<Vehicle> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Vehicle::getVehicleId, vehicleId);
        updateWrapper.in(Vehicle::getState, VehicleStateInfo.IDLE, VehicleStateInfo.NEED_CHARGING,VehicleStateInfo.CHARGING);
        updateWrapper.set(Vehicle::getTaskId, taskId);
        updateWrapper.set(Vehicle::getState, VehicleStateInfo.EXECUTING);
        return vehicleMapper.update(null, updateWrapper);
    }

    @Override
    public int updateSubTaskInfo(String vehicleId, String subTaskId) {
        LambdaUpdateWrapper<Vehicle> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Vehicle::getVehicleId, vehicleId);
        updateWrapper.set(Vehicle::getSubTaskId, subTaskId);
        return vehicleMapper.update(null, updateWrapper);
    }

    @Override
    public int updateVehicleTaskComplete(String vehicleId) {
        LambdaUpdateWrapper<Vehicle> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(Vehicle::getVehicleId, vehicleId);
        wrapper.set(Vehicle::getState, VehicleStateInfo.IDLE);
        wrapper.set(Vehicle::getTaskId, null);
        wrapper.set(Vehicle::getSubTaskId, null);
        return vehicleMapper.update(null, wrapper);
    }

    @Override
    public int updateVehicleState(String vehicleId, String oldState, String newState) {
        LambdaUpdateWrapper<Vehicle> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Vehicle::getVehicleId, vehicleId);
        updateWrapper.eq(Vehicle::getState, oldState);
        updateWrapper.set(Vehicle::getState, newState);
        return vehicleMapper.update(null, updateWrapper);
    }

    @Override
    public int updateVehicleState(String vehicleId, String state) {
        LambdaUpdateWrapper<Vehicle> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(Vehicle::getVehicleId, vehicleId);
        updateWrapper.set(Vehicle::getState, state);
        return vehicleMapper.update(null, updateWrapper);
    }


}
