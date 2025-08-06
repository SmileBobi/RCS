package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.pinai.rcs.common.cache.CacheManager;
import com.pinai.rcs.constant.CacheKeyPrefixEnum;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import com.pinai.rcs.service.VehicleCurrentService;
import com.pinai.rcs.service.VehicleService;
import com.pinai.rcs.service.netty.service.VehicleMsgCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VehicleMsgCacheServiceImpl implements VehicleMsgCacheService {

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Override
    public VehicleCurrent getVehicleCurrent(String vehicleId) {
        if (StrUtil.isBlank(vehicleId)) {
            return null;
        }
        return vehicleCurrentService.getById(vehicleId);
    }

    @Override
    public boolean setVehicleCurrent(VehicleCurrent vehicleCurrent) {
        return vehicleCurrentService.updateById(vehicleCurrent);
    }

    @Override
    public Vehicle getVehicleInfo(String vehicleId) {
        if (StrUtil.isBlank(vehicleId)) {
            return null;
        }
        QueryWrapper<Vehicle> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(Vehicle::getVehicleId, vehicleId);
        return vehicleService.getOne(wrapper);
    }

    @Override
    public boolean saveVehicleTask(VehicleSubTaskPO task, String vehicleId) {
        String key = CacheKeyPrefixEnum.VEHICLE_TASK.getCacheKey(vehicleId);
        cacheManager.set(key, task);
        return true;
    }

    @Override
    public VehicleSubTaskPO getVehicleTask(String vehicleId) {
        String key = CacheKeyPrefixEnum.VEHICLE_TASK.getCacheKey(vehicleId);
        return cacheManager.get(key);
    }

    @Override
    public boolean delVehicleTask(String vehicleId) {
        String key = CacheKeyPrefixEnum.VEHICLE_TASK.getCacheKey(vehicleId);
        long result = cacheManager.delete(key);
        if (result > 0) {
            return true;
        }
        return false;
    }

    @Override
    public String getVehiclePauseMsg(String vehicleId) {
        String key = CacheKeyPrefixEnum.VEHICLE_PAUSE_STATE.getCacheKey(vehicleId);
        return cacheManager.get(key);
    }

    @Override
    public boolean setVehiclePauseMsg(String vehicleId, String time) {
        String key = CacheKeyPrefixEnum.VEHICLE_PAUSE_STATE.getCacheKey(vehicleId);
        cacheManager.set(key, time);
        return true;
    }

    @Override
    public boolean delVehiclePauseMsg(String vehicleId) {
        String key = CacheKeyPrefixEnum.VEHICLE_PAUSE_STATE.getCacheKey(vehicleId);
        return cacheManager.delete(key) > 0 ? true : false;
    }
}
