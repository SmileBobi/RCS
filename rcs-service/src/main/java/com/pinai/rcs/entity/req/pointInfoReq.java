package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "坐标点详细信息")
public class pointInfoReq implements Serializable {

    @ApiModelProperty(value = "坐标x")
    private Double pointX;

    @ApiModelProperty(value = "坐标y")
    private Double pointY;
}
