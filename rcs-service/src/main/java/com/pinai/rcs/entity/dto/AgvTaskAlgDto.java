package com.pinai.rcs.entity.dto;

import lombok.Data;

import java.util.Date;

@Data
public class AgvTaskAlgDto extends BaseTaskAlgDto {

    private String shelfCode;

    /**
     * 货架的点坐标
     */
    private Long shelfPointId;

    /**
     * 货架状态
     */
    private String shelfState;

    /**
     * 货架的 x 真实坐标
     */
    private Integer shelfX;

    /**
     * 货架的 y 真实坐标
     */
    private Integer shelfY;

}
