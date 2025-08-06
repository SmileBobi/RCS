package com.pinai.rcs.entity.dto;

import lombok.Data;

@Data
public class AmrMapDataDto{

    /**
     * 转换原点id（t_constrast_point表id）
     */
    private Long convertOriginId;
    /**
     * 坐标转换角
     */
    private Double conversionAngle;

}
