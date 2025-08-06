package com.pinai.rcs.entity.dto;

import lombok.Data;

@Data
public class PauseTaskDto {

    /**
     * 任务ID
     */
    String taskId;

    /**
     * 暂停原因
     */
    String pauseReason;

}
