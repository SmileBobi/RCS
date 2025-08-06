package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(description = "新建围栏信息")
public class EnclosureAddReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图id", required = true)
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "围栏名称", required = true)
    @NotNull
    @NotBlank
    private String name;

    @ApiModelProperty(value = "围栏点集合", required = true)
    @NotNull
    private List<Coordinate> points;
}
