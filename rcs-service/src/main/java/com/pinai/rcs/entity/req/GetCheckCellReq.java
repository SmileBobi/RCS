package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;

@Data
@ApiModel(value = "绘制选中框返参")
public class GetCheckCellReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图id")
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "坐标点")
    @NotNull
    private ArrayList<pointInfoReq> points;
}
