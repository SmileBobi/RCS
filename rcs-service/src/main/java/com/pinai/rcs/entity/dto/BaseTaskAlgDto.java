package com.pinai.rcs.entity.dto;

import lombok.Data;

@Data
public class BaseTaskAlgDto {

    private String taskId;

    private String mapId;

    private String deviceType;

    private String transferType;

    private int priority;

    private String taskType;

    private String status;

    private String vehicleId;

}
