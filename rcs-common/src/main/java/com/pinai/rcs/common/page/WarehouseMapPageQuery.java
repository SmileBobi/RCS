package com.pinai.rcs.common.page;

import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "分页查询地图")
public class WarehouseMapPageQuery extends AbstractPageQueryRestRequest {
    @ApiModelProperty(value = "地图名称", required = false)
    private String name;

    @ApiModelProperty(value = "地图编号", required = false)
    private String mapCode;

    @ApiModelProperty(value = "地图状态，01：未启用，00：启用", required = false)
    private String status;
}
