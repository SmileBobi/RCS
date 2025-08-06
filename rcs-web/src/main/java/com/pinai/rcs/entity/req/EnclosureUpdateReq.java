package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(description = "修改围栏信息")
public class EnclosureUpdateReq extends AbstractRestRequest {
    @ApiModelProperty(value = "围栏id", required = true)
    @NotNull
    private Long id;

    @ApiModelProperty(value = "围栏名称", required = true)
    private String name;

    @ApiModelProperty(value = "围栏点集合", required = true)
    private List<Coordinate> pointList;
}
