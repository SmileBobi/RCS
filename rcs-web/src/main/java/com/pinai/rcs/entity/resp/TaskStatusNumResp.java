package com.pinai.rcs.entity.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "不同任务类型对应数据返参")
public class TaskStatusNumResp implements Serializable {

    @ApiModelProperty(value = "待处理任务数量")
    private long pendingTaskNum;

    @ApiModelProperty(value = "进行中任务数量")
    private long executingTaskNum;

    @ApiModelProperty(value = "暂停任务数量")
    private long pauseTaskNum;

    @ApiModelProperty(value = "维护任务数量")
    private long maintainTaskNum;

    @ApiModelProperty(value = "异常任务数量")
    private long errorTaskNum;
}
