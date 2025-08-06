package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class WarehouseMapInfo {
    @ApiModelProperty("地图主键ID")
    private Long id;

    @ApiModelProperty("地图编号")
    private String mapCode;

    @ApiModelProperty("地图名称")
    private String name;

    @ApiModelProperty("地图状态")
    private String status;

    @ApiModelProperty("仓库主键ID")
    private Long warehouseId;

    @ApiModelProperty("仓库编号")
    private String wId;

    @ApiModelProperty("仓库名称")
    private String wName;
}
