package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 车辆操作的枚举
 *
 * @author pinai
 * @date 2021/11/17
 */
@AllArgsConstructor
@Getter
public enum AgvVehicleOperationEnum {
    MOVE("MOVE", "移动"),
    ROUTE("ROUTE", "发送路径:初始化 AGV 移动任务，将 agv 移动的起点、路径中需要转弯的点，终点发给 agv，字段 steps"),
    STOP("STOP", "停止，取消当前所有任务"),
    PAUSE("PAUSE", "停止"),
    LIFTUP("LIFTUP", " 顶升托盘：agv 将货架举起。"),
    PUTWN("PUTWN", "放下托盘：agv 将货架放下"),
    RECOVER("RECOVER", "恢复"),
    CHARGE("CHARGE", "充电指令"),
    STOP_CHARGE("STOP_CHARGE", "停止充电");
    /**
     * 状态类型
     */
    private String code;

    /**
     * 解释
     */
    private String desc;

    public static AgvVehicleOperationEnum getEnumByCode(String code) {
        for (AgvVehicleOperationEnum operationEnum : AgvVehicleOperationEnum.values()) {
            if (operationEnum.getCode().equals(code)) {
                return operationEnum;
            }
        }
        return null;
    }
}
