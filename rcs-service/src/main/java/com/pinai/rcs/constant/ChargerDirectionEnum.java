package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 充电桩方向
 */
@Getter
@AllArgsConstructor
public enum ChargerDirectionEnum {
    up(90,"向上"),
    down(-90,"向下"),
    right(0,"向右"),
    turn_left_left(180,"左转向左"),
    turn_right_left(-180,"右转向左")
    ;

    private Integer directionType;
    private String description;

    public static ChargerDirectionEnum getEnumByDirection(Integer directionType) {
        for (ChargerDirectionEnum chargerDirectionEnum : ChargerDirectionEnum.values()) {
            if (chargerDirectionEnum.getDirectionType().equals(directionType)) {
                return chargerDirectionEnum;
            }
        }
        return null;
    }
}
