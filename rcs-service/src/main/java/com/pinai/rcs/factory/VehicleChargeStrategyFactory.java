package com.pinai.rcs.factory;

import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.service.ChargingManagementService;
import com.pinai.rcs.service.netty.service.VehicleNettyReceiveMsgService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 汽车充电策略工厂
 *
 * @author pinai
 * @date 2021/10/11
 */
@Component
public class VehicleChargeStrategyFactory {

    private static final Map<DeviceTypeEnum, ChargingManagementService> cache = new ConcurrentHashMap<>();

    public VehicleChargeStrategyFactory(List<ChargingManagementService> vehicleNettyReceiveMsgServices) {
        for (ChargingManagementService msgService : vehicleNettyReceiveMsgServices) {
            DeviceTypeAnnotation annotation = msgService.getClass().getAnnotation(DeviceTypeAnnotation.class);
            if (annotation != null) {
                cache.put(annotation.value(), msgService);
            }
        }
    }

    public ChargingManagementService getStrategy(String deviceType) {
        DeviceTypeEnum deviceTypeEnum = DeviceTypeEnum.getEnumByDeviceType(deviceType);
        return cache.get(deviceTypeEnum);
    }
}
