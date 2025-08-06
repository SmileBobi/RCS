package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "新建固定点信息")
public class FixedPointAddReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图id", required = true)
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "固定点名称", required = true)
    @NotNull
    @NotBlank
    private String name;

    @ApiModelProperty(value = "固定点类型", required = true)
    @NotNull
    private Integer type;

    @ApiModelProperty(value = "实际x坐标", required = true)
    @NotNull
    private Integer x;

    @ApiModelProperty(value = "实际y坐标", required = true)
    @NotNull
    private Integer y;

    @ApiModelProperty(value = "偏航角", required = true)
    @NotNull
    private Double yawAngle;
}
