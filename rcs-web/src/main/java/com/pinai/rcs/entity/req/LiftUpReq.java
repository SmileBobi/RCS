package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "顶升指令")
public class LiftUpReq extends AbstractRestRequest {

    @NotEmpty
    @NotNull
    @ApiModelProperty(value = "车辆ID", required = true)
    private String vehicleId;

    @NotEmpty
    @NotNull
    @ApiModelProperty(value = "货架二维码", required = true)
    private String qrCode;

}
