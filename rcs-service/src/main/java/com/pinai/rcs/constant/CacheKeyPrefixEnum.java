package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;

/**
 * 缓存 key 的前缀
 */
public enum CacheKeyPrefixEnum {
    USER("user"),
    VEHICLE_TRAFFIC_CONTROL("vehicle:trafficControl"),
    VEHICLE_TASK("vehicle:task"),
    VEHICLE_PAUSE_STATE("vehicle:PauseState"),
    TASK_OPERATION_STATUS("task:operation:state"),
    AUTO_ROLE("AUTO:ROLE"),
    AUTO_USER("AUTO:USER"),
    AUTO_PERMISSION("AUTO:PERMISSION");

    CacheKeyPrefixEnum(String prefix) {
        this.prefix = prefix;
    }

    private String prefix;

    public String getPrefix() {
        return prefix;
    }

    public String getCacheKey(String key) {
        return this.getPrefix() + StrUtil.COLON + key;
    }
}
