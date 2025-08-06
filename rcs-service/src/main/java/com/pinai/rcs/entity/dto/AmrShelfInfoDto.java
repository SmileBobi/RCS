package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmrShelfInfoDto implements Serializable {

    /**
     * 货架编号
     */
    private Long shelfId;
    /**
     * 货架层数
     */
    private Integer numberOfLayers;

    /**
     * 商品在货架当前层数
     */
    private Integer currentLayer;

    /**
     * 总栅栏格
     */
    private Integer totalGridNumber;

    /**
     * 商品当前栅格
     */
    private Integer currentGrid;

}
