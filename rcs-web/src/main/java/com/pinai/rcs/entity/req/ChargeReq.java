package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "充电指令")
public class ChargeReq  extends AbstractRestRequest {

    @NotEmpty
    @NotNull
    @ApiModelProperty(value = "充电口方向", required = true)
    private int evChargeDirection;

    @NotEmpty
    @NotNull
    @ApiModelProperty(value = "车辆ID", required = true)
    private String vehicleId;

}
