package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ChargingQueueEnum {
    CHARGING_HIGH_PRIORITY("1", "充电高优先级"),
    CHARGING_LOW_PRIORITY("2", "充电低优先级"),
    CHARGING_QUEUE_START("1", "充电中"),
    CHARGING_QUEUE_WAIT("2", "待充电"),
    CHARGING_QUEUE_END("3", "充电结束、待移除"),
    CHARGING_MANUAL("1", "手动"),
    CHARGING_NOT_MANUAL("2", "未手动"),
    CHARGING_TASK_TOP("1", "置顶"),
    CHARGING_TASK_NOT_TOP("2", "不置顶");

    /**
     * 状态类型
     */
    private String type;

    /**
     * 解释
     */
    private String stateDesc;
}
