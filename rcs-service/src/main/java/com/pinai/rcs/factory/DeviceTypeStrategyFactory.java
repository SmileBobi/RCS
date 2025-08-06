package com.pinai.rcs.factory;

import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.service.DeviceTaskStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DeviceTypeStrategyFactory {

    private static final Map<DeviceTypeEnum, DeviceTaskStrategy> cache = new ConcurrentHashMap<>();

    @Autowired
    public DeviceTypeStrategyFactory(List<DeviceTaskStrategy> deviceTaskStrategyList) {
        for (DeviceTaskStrategy deviceTaskStrategy : deviceTaskStrategyList) {
            DeviceTypeAnnotation annotation = deviceTaskStrategy.getClass().getAnnotation(DeviceTypeAnnotation.class);
            if (annotation != null) {
                cache.put(annotation.value(), deviceTaskStrategy);
            }
        }
    }

    public static DeviceTaskStrategy getStrategy(String deviceType) {
        DeviceTypeEnum deviceTypeEnum = DeviceTypeEnum.getEnumByDeviceType(deviceType);
        return cache.get(deviceTypeEnum);
    }

}
