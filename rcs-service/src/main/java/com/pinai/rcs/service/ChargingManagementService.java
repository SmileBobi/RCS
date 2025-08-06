package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.ChargerStrategy;

public interface ChargingManagementService {

    /**
     * 启动车辆充电
     */
    void startVehicleCharging();

    /**
     * 停止车辆充电
     */
    void stopVehicleCharging(ChargerStrategy strategy);
}
