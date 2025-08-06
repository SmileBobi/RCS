package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class VehicleModelDto {

    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("小车型号名称")
    private String modelName;

    @ApiModelProperty("适配器名称")
    private String adapterName;

    @ApiModelProperty("适配器名称")
    private String manufactorName;
}
