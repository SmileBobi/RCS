package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "修改异常类型")
public class VehicleErrorUpdateReq extends AbstractRestRequest {

    @ApiModelProperty(value = "id", required = true)
    @NotNull
    private Long id;

    @ApiModelProperty(value = "异常类型", required = true)
    @NotNull
    @NotBlank
    private String errorType;

    @ApiModelProperty(value = "异常详情", required = true)
    @NotNull
    @NotBlank
    private String errorDetails;

    @ApiModelProperty(value = "异常等级", required = true)
    @NotNull
    private Integer errorGrade;
}
