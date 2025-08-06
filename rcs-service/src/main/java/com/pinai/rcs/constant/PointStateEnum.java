package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PointStateEnum {

    FREE("00", "空闲"),
    OCCUPID("01", "已占用"),
    OBSTACLE("04", "障碍物"),
    PREOCCUPID("05", "预占用");

    private String state;
    private String desc;

    public static PointStateEnum getEnumByType(String type) {
        for (PointStateEnum pointStateEnum : PointStateEnum.values()) {
            if (pointStateEnum.getState().equals(type)) {
                return pointStateEnum;
            }
        }
        return null;
    }

}
