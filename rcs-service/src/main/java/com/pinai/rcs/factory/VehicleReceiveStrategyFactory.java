package com.pinai.rcs.factory;

import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.service.netty.service.VehicleNettyReceiveMsgService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class VehicleReceiveStrategyFactory {

    private static final Map<DeviceTypeEnum, VehicleNettyReceiveMsgService> CACHE = new ConcurrentHashMap<>();

    public VehicleReceiveStrategyFactory(List<VehicleNettyReceiveMsgService> vehicleNettyReceiveMsgServices) {
        for (VehicleNettyReceiveMsgService msgService : vehicleNettyReceiveMsgServices) {
            DeviceTypeAnnotation annotation = msgService.getClass().getAnnotation(DeviceTypeAnnotation.class);
            if (annotation != null) {
                CACHE.put(annotation.value(), msgService);
            }
        }
    }

    public VehicleNettyReceiveMsgService getStrategy(String deviceType) {
        DeviceTypeEnum deviceTypeEnum = DeviceTypeEnum.getEnumByDeviceType(deviceType);
        return CACHE.get(deviceTypeEnum);
    }
}
