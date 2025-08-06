package com.pinai.rcs.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TaskQueryDto {

    private int pageNo;

    private int pageSize;

    private String taskId;

    private String taskType;

    private List<String> taskStatus;

    private String shelfId;

    private String vehicleId;

    private String deviceType;

    private Date taskStartTime1;

    private Date taskStartTime2;

}
