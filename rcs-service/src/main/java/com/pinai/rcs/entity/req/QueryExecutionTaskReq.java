package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "查询是否可以暂停地图")
public class QueryExecutionTaskReq {

    @ApiModelProperty(value = "地图", required = true)
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "地图类型", required = true)
    @NotNull
    @NotBlank
    private String deviceType;
}
