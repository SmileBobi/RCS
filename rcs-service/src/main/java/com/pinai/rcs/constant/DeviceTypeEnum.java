package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备类型
 */
@AllArgsConstructor
@Getter
public enum DeviceTypeEnum {
    AGV("1", "AGV"),
    AMR("2", "AMR");

    private String deviceType;
    private String deviceDesc;

    public static DeviceTypeEnum getEnumByDeviceType(String deviceType) {
        for (DeviceTypeEnum deviceTypeEnum : DeviceTypeEnum.values()) {
            if (deviceTypeEnum.deviceType.equals(deviceType)) {
                return deviceTypeEnum;
            }
        }
        return null;
    }

    public static String getDescByDeviceType(String deviceType) {
        DeviceTypeEnum deviceTypeEnum = getEnumByDeviceType(deviceType);
        return deviceType == null ? StrUtil.EMPTY : deviceTypeEnum.getDeviceDesc();
    }
}
