package com.pinai.rcs.entity.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "任务查询入参")
public class TaskQueryReq extends AbstractPageQueryRestRequest {

    @ApiModelProperty(value = "任务ID")
    private String taskId;

    @ApiModelProperty(value = "任务类型")
    private String taskType;

    @ApiModelProperty(value = "任务状态")
    private List<String> taskStatus;

    @ApiModelProperty(value = "货架编号")
    private String shelfId;

    @ApiModelProperty(value = "车辆编号")
    private String vehicleId;

    @ApiModelProperty(value = "车辆类型")
    private String deviceType;

    @ApiModelProperty(value = "任务开始时间前区间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date taskStartTime1;

    @ApiModelProperty(value = "任务开始时间后区间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date taskStartTime2;

}
