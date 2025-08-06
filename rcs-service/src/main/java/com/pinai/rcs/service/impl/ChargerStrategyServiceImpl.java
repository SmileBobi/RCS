package com.pinai.rcs.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.entity.db.ChargerStrategy;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.mapper.ChargerStrategyMapper;
import com.pinai.rcs.service.ChargerStrategyService;
import com.pinai.rcs.service.VehicleCurrentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChargerStrategyServiceImpl extends ServiceImpl<ChargerStrategyMapper, ChargerStrategy> implements ChargerStrategyService {
    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Override
    public boolean isMeetChargingConditions(String vehicleId) {
        VehicleCurrent current = vehicleCurrentService.getById(vehicleId);
        if (ObjectUtil.isEmpty(current)) {
            return false;
        }
        ChargerStrategy strategy = getChargerStrategy();
        int minEqThreshold = strategy.getMinEqThreshold();
        return Integer.parseInt(current.getEnergyLevel()) < minEqThreshold;
    }

    @Override
    public ChargerStrategy getChargerStrategy() {
        return getOne(null);
    }
}
