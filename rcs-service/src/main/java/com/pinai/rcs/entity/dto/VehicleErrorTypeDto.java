package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
@NoArgsConstructor
public class VehicleErrorTypeDto {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("适配器名称")
    private String errorType;
}
