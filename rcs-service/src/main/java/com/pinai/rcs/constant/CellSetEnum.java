package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CellSetEnum {

    AGVMAP("01", "AGV地图"),
    NOMAP("03", "非地图"),
    CELLDIRECTION("04", "单元格方向");

    private String setType;
    private String desc;

    public static CellSetEnum getEnumByType(String type) {
        for (CellSetEnum cellSetEnum : CellSetEnum.values()) {
            if (cellSetEnum.getSetType().equals(type)) {
                return cellSetEnum;
            }
        }
        return null;
    }

}
