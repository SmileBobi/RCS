package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SubTaskTypeEnum {

    MOVE("01", "移动"),
    LIFT("02", "顶升货架"),
    LAY_DOWN("03", "放下货架"),
    CHARGE("04", "充电"),
    STOP_CHARGE("05", "停止充电");

    private final String type;
    private final String descr;

    public static SubTaskTypeEnum getEnumByType(String type) {
        for (SubTaskTypeEnum subTaskTypeEnum : SubTaskTypeEnum.values()) {
            if (subTaskTypeEnum.getType().equals(type)) {
                return subTaskTypeEnum;
            }
        }
        return null;
    }

    public static String getDescrByType(String type) {
        SubTaskTypeEnum subTaskTypeEnum = getEnumByType(type);
        return subTaskTypeEnum == null ? null : subTaskTypeEnum.getDescr();
    }

}
