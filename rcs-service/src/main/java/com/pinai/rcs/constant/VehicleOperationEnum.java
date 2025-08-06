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
public enum VehicleOperationEnum {
    AMR_MOVE("MOVE", "amr移动"),
    AMR_PAUSE("PAUSE", "停止"),
    AMR_RECOVER("RECOVER", "恢复"),
    AMR_CHARGE("CHARGE", "充电指令"),
    AMR_STOP_CHARGE("STOP_CHARGE", "停止充电"),
    AMR_INITIAL_POSE("INITIAL_POSE", "重新定位");

    /**
     * 状态类型
     */
    private String code;

    /**
     * 解释
     */
    private String desc;

    public static VehicleOperationEnum getEnumByCode(String code) {
        for (VehicleOperationEnum operationEnum : VehicleOperationEnum.values()) {
            if (operationEnum.getCode().equals(code)) {
                return operationEnum;
            }
        }
        return null;
    }
}
