package com.pinai.rcs.entity.db;

import lombok.Data;

@Data
public class SubtaskGoodsInfo {

    private String commodityId;

    /**
     * 商品名称
     */
    private String commodityName;

    /**
     * 商品sku
     */
    private String commodityImage;

    /**
     * 商品数量
     */
    private Integer commodityQuantity;

    /**
     * 商品：1、卸货/ 2、装货
     */
    private String loadingAndUnloading;

    /**
     * amr货架信息
     */
    private AmrShelfInfo amrShelfInfo;

}
