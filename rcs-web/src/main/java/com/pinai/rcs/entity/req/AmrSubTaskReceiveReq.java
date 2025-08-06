package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "AMR子任务请求参数")
public class AmrSubTaskReceiveReq extends AbstractRestRequest {

    @ApiModelProperty(value = "目的地点")
    private String destinationPointName;

    @ApiModelProperty(value = "商品信息列表")
    private List<SubTaskGoodsInfoReq> goodsInfoList;

}
