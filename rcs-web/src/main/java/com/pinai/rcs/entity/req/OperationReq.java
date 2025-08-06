package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@ApiModel("指令调度")
@Data
public class OperationReq extends AbstractRestRequest {

    @NotNull
    @NotEmpty
    @ApiModelProperty(value = "车辆ID", required = true)
    private String vehicleId;

    @NotNull
    @NotEmpty
    @ApiModelProperty(value = "指令操作码：顶升：LIFTUP 放下：PUTWN 充电：CHARGE", required = true)
    private String operationCode;
}
