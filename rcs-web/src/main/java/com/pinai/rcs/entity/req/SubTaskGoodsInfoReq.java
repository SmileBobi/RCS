package com.pinai.rcs.entity.req;

import com.pinai.rcs.entity.dto.AmrShelfInfoDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "子任务商品信息")
public class SubTaskGoodsInfoReq implements Serializable {

    @ApiModelProperty(value = "商品ID")
    private String commodityId;

    @ApiModelProperty(value = "商品名称")
    private String commodityName;

    @ApiModelProperty(value = "商品图片")
    private String commodityImage;

    @ApiModelProperty(value = "商品数量")
    private Integer commodityQuantity;

    @ApiModelProperty(value = "商品：1、卸货/ 2、装货")
    private String loadingAndUnloading;

    @ApiModelProperty(value = "amr货架信息")
    private AmrShelfInfoReq amrShelfInfo;

}
