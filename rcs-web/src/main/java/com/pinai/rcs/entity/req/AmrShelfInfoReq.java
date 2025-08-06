package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "AMR货架信息")
public class AmrShelfInfoReq extends AbstractRestRequest {

    @ApiModelProperty(value = "货架编号")
    private Long shelfId;

    @ApiModelProperty(value = "货架层数")
    private Integer numberOfLayers;

    @ApiModelProperty(value = "商品在货架当前层数")
    private Integer currentLayer;

    @ApiModelProperty(value = "总珊栏格")
    private Integer totalGridNumber;

    @ApiModelProperty(value = "商品当前栅格")
    private Integer currentGrid;

}
