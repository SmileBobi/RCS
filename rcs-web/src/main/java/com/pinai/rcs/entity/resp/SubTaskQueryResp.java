package com.pinai.rcs.entity.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "子任务查询返回参数")
public class SubTaskQueryResp implements Serializable {

    @ApiModelProperty(value = "主任务ID")
    private String taskId;

    @ApiModelProperty(value = "子任务ID")
    private String subtaskId;

    @ApiModelProperty(value = "子任务类型")
    private String subTaskType;

    @ApiModelProperty(value = "子任务类型描述")
    private String subTaskTypeDesc;

    @ApiModelProperty(value = "子任务状态")
    private String subTaskStatus;

    @ApiModelProperty(value = "子任务状态描述")
    private String subTaskStatusDesc;

    @ApiModelProperty(value = "执行顺序")
    private Integer seq;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String finishTime;


}
