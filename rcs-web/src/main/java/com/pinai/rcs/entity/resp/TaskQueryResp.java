package com.pinai.rcs.entity.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "任务查询返参")
public class TaskQueryResp implements Serializable {

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "任务类型")
    private String taskType;

    @ApiModelProperty(value = "任务类型描述")
    private String taskTypeDesc;

    @ApiModelProperty(value = "任务状态")
    private String taskStatus;

    @ApiModelProperty(value = "任务状态描述")
    private String taskStatusDesc;

    @ApiModelProperty(value = "货架编号")
    private String shelfCode;

    @ApiModelProperty(value = "车辆类型")
    private String deviceType;

    @ApiModelProperty(value = "设备类型描述")
    private String deviceTypeDesc;

    @ApiModelProperty(value = "车辆ID")
    private String vehicleId;

    @ApiModelProperty(value = "优先级")
    private Integer priority;

    @ApiModelProperty(value = "优先级描述")
    private String priorityDesc;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String finishTime;

}
