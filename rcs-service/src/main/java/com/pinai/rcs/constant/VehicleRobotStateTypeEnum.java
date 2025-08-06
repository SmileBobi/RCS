package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum VehicleRobotStateTypeEnum {
    AGV_STATE_IDLE("0", "空闲"),
    AGV_STATE_AWAIT("1", "已接收到ROUTE指令、准备移动"),
    AGV_STATE_WORKING("2", "执行任务中、执行移动、举起或放下货架、校验、旋转相关命令为此状态"),
    AGV_STATE_CHARGER("3", "充电中"),
    AGV_STATE_ERROR("4", "异常"),
    AGV_STATE_PAUSE("5", "暂停");

    /**
     * 状态类型
     */
    private String stateType;

    /**
     * 解释
     */
    private String stateDesc;

}
