package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "转换canvas坐标")
public class AmrRelocationReq extends AbstractRestRequest {
    @ApiModelProperty(value = "地图id", required = true)
    @NotNull
    private String amrId;

    @ApiModelProperty(value = "slamX坐标", required = true)
    @NotNull
    private Integer x;

    @ApiModelProperty(value = "slamY坐标", required = true)
    @NotNull
    private Integer y;

    @ApiModelProperty(value = "偏航角", required = true)
    @NotNull
    private Double theta;
}
