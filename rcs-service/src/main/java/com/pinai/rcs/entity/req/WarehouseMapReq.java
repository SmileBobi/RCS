package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(description = "编辑货架信息")
public class WarehouseMapReq extends AbstractRestRequest {

    @ApiModelProperty(value = "货架ID", required = true)
    @NotNull
    private Integer id;

    @ApiModelProperty(value = "货架状态", required = false)
    private String state;

    @ApiModelProperty(value = "启用状态", required = false)
    private String enabled;

    @ApiModelProperty(value = "逻辑删除", required = false)
    private List deleteFlag;
}
