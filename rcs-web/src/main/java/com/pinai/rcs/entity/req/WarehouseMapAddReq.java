package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "agv新建地图")
public class WarehouseMapAddReq {

    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    @NotBlank
    private String name;

    @ApiModelProperty(value = "单元格高度 x(PX)", required = true)
    @NotNull
    private Integer length;

    @ApiModelProperty(value = "单元格宽度 y(PX)", required = true)
    @NotNull
    private Integer width;

    @ApiModelProperty(value = "行数", required = true)
    @NotNull
    private Integer lineNumber;

    @ApiModelProperty(value = "列数", required = true)
    @NotNull
    private Integer columnNumber;

    @ApiModelProperty(value = "当前地图单元格的真实长度", required = true)
    @NotNull
    private Integer houseLength;

    @ApiModelProperty(value = "当前地图单元格的真实宽度", required = true)
    @NotNull
    private Integer houseWidth;
}
