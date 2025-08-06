package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "新建异常预警信息")
public class VehicleErrorRecordAddReq extends AbstractRestRequest {

    @ApiModelProperty(value = "任务编号", required = true)
    private String taskId;

    @ApiModelProperty(value = "任务类型", required = true)
    private String taskType;

    @ApiModelProperty(value = "车辆编号", required = true)
    @NotNull
    @NotBlank
    private String vehicleId;

    @ApiModelProperty(value = "车辆类型", required = true)
    @NotNull
    @NotBlank
    private String deviceType;

    @ApiModelProperty(value = "异常类型id", required = true)
    @NotNull
    private Integer errorId;
}
