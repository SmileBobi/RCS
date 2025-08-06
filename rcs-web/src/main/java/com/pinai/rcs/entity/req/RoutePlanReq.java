package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "路径规划入参")
public class RoutePlanReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图ID", required = true)
    private Long mapId;

    @ApiModelProperty(value = "起点pointId", required = true)
    private Long srcPointId;

    @ApiModelProperty(value = "终点pointId", required = true)
    private Long desPointId;

    @ApiModelProperty(value = "是否托着货架")
    private boolean underShelf;

}
