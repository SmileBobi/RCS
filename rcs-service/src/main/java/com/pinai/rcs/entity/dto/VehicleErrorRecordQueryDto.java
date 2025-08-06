package com.pinai.rcs.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
public class VehicleErrorRecordQueryDto {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("任务编号")
    private String taskId;

    @ApiModelProperty("任务类型")
    private String taskType;

    @ApiModelProperty("小车编号")
    private String vehicleId;

    @ApiModelProperty("车辆类型")
    private String deviceType;

    @ApiModelProperty("异常id")
    private Integer errorId;

    @ApiModelProperty("异常类型")
    private String errorType;

    @ApiModelProperty("异常原因")
    private String errorDetails;

    @ApiModelProperty("异常等级")
    private Integer errorGrade;

    @ApiModelProperty("异常状态 0 已解决 1 未解决")
    private Integer state;

    @ApiModelProperty("创建用户")
    private String createUser;

    @ApiModelProperty("处理用户")
    private String handleUser;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("结束时间")
    private Date endTime;
}
