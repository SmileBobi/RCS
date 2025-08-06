package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "查询不同任务车辆信息")
public class AmrMapUpdateReq {

    @ApiModelProperty(value = "操作类型", required = true)
    @NotNull
    private Integer type;

    @ApiModelProperty(value = "地图id", required = true)
    @NotNull
    private Long id;

    @ApiModelProperty(value = "地图状态，01：未启用，00：启用")
    private String status;
}
