package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PointTypeEnum {

    ROAD("0101", "道路区"),
    STORAGE("0102", "存储区"),
    CHARAGE("0103", "充电区"),
    OBSTACLE("0104", "障碍区"),
    AMR_PARKING("0", "停车区"),
    AMR_CHARGE("1", "AMR充电区"),
    AMR_PACKAGE("2", "打包区"),
    NONE("0301", "非地图单元格");

    private String type;
    private String desc;

    public static PointTypeEnum getEnumByType(String type) {
        for (PointTypeEnum pointTypeEnum : PointTypeEnum.values()) {
            if (pointTypeEnum.getType().equals(type)) {
                return pointTypeEnum;
            }
        }
        return null;
    }

}
