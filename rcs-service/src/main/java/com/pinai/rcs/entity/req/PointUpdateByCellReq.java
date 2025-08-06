package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(value = "选中单元格修改坐标")
public class PointUpdateByCellReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图id")
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "坐标点数组")
    @NotNull
    private List<pointInfoReq> pointList;

    @ApiModelProperty(value = "单元格类型")
    @NotNull
    private List<String> typeList;
}
