package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.validator.TypeValidator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "修改充电桩")
public class ChargerStateReq extends AbstractRestRequest {

    @ApiModelProperty(value = "主键id", required = true)
    @NotNull
    private String id;

    @ApiModelProperty(value = "启用状态：01 空闲 04：关机或禁用", required = true)
    @NotNull
    @NotBlank
    @TypeValidator(value = {"04", "01"}, message = "启用状态：01 空闲 04：关机或禁用")
    private String state;
}
