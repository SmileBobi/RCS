package com.pinai.rcs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.ChargerStrategy;

public interface ChargerStrategyService extends IService<ChargerStrategy> {

    /**
     * 是否满足充电条件：true：可充电 false：不可充电
     *
     * @param vehicleId
     * @return
     */
    boolean isMeetChargingConditions(String vehicleId);


    /**
     * 获取
     *
     * @return {@link ChargerStrategy}
     */
    ChargerStrategy getChargerStrategy();
}
