package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TaskStatusNumDto {

    /**
     * 待处理任务数量
     */
    private long pendingTaskNum;

    /**
     * 进行中任务数量
     */
    private long executingTaskNum;

    /**
     * 暂停任务数量
     */
    private long pauseTaskNum;

    /**
     * 维护任务数量
     */
    private long maintainTaskNum;

    /**
     * 异常任务数量
     */
    private long errorTaskNum;

}
