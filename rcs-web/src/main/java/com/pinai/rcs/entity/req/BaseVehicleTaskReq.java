package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 基地车任务要求
 *
 * @author pinai
 * @date 2021/11/18
 */
@Data
@ApiModel(value = "车辆调度任务接口基类")
public class BaseVehicleTaskReq extends AbstractRestRequest {

    @ApiModelProperty(value = "车辆编号")
    @NotBlank(message = "车辆编号不能为空")
    @NotNull
    private String vehicleId;

    @ApiModelProperty(value = "指令码")
    @NotBlank(message = "指令码不能为空")
    @NotNull
    private String generalType;

    @ApiModelProperty(value = "x")
    private int x;

    @ApiModelProperty(value = "y")
    private int y;
}
