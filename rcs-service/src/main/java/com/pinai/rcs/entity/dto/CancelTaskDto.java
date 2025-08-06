package com.pinai.rcs.entity.dto;

import lombok.Data;

@Data
public class CancelTaskDto {

    private String taskId;

    private String cancelReason;

}
