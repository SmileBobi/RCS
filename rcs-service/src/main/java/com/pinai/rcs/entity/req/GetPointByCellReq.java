package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(value = "选中单元格查询单元格信息")
public class GetPointByCellReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图id")
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "坐标点")
    @NotNull
    private pointInfoReq point;
}
