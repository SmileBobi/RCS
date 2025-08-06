package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.entity.db.Vehicle;

public interface VehicleCreateConfigService {
    /**
     * 创建车辆发送和接受线程
     * @param vehicle
     */
    void createConfigService(Vehicle vehicle);
}
