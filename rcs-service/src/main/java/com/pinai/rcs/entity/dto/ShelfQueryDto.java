package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShelfQueryDto {
    /**
     *货架ID
     */
    private Integer id;

    /**
     *货架编码
     */
    private String shelfCode;

    /**
     *仓库ID
     */
    private Integer warehouseId;
    /**
     *仓库名称
     */
    private String wName;
    /**
     *地图ID
     */
    private Long mapId;

    /**
     *坐标ID
     */
    private Long pointId;

    /**
     *坐标x
     */
    private Integer x;

    /**
     *坐标y
     */
    private Integer y;

    /**
     *货架状态
     */
    private String state;

    /**
     *货架类型
     */
    private String type;

    /**
     *货架方向
     */
    private Double direction;

    /**
     *二维码序列
     */
    private String qrCode;

    /**
     *创建人
     */
    private String creater;

    /**
     *创建时间
     */
    private String createTime;

    /**
     *启用状态
     */
    private String enabled;

    /**
     * 是真实货架还是模拟货架 1：真实，0：模拟
     */
    private Integer realShelf;
}
