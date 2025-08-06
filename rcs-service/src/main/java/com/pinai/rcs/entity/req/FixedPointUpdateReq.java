package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "修改围栏信息")
public class FixedPointUpdateReq extends AbstractRestRequest {
    @ApiModelProperty(value = "固定点id", required = true)
    @NotNull
    private Long id;

    @ApiModelProperty(value = "固定点名称", required = true)
    private String name;

    @ApiModelProperty(value = "固定点类型", required = true)
    private Integer type;

    @ApiModelProperty(value = "实际x坐标", required = true)
    private Integer x;

    @ApiModelProperty(value = "实际y坐标", required = true)
    private Integer y;

    @ApiModelProperty(value = "偏航角", required = true)
    private Double yawAngle;
}
