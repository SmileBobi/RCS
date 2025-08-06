package com.pinai.rcs.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AmrCommodityDto implements Serializable{

    /**
     * 商品id
     */
    private Long commodityId;

    /**
     * 商品名称
     */
    private String commodityName;

    /**
     * 商品图片
     */
    private String commodityImage;

    /**
     * 商品数量
     */
    private String commodityQuantity;

    /**
     * 商品：1、卸货/ 2、装货
     */
    private String loadingAndUnloading;

    /**
     * AMR货架信息
     */
    private AmrShelfInfoDto amrShelfInfoDto;
}
