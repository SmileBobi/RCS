package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("t_vehicle")
@EqualsAndHashCode(callSuper = false)
public class Vehicle implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String vehicleId;

    private String vehicleIp;

    private String serialNumber;

    private String taskId;

    private String subTaskId;

    private Long modelId;

    private String state;

    private String enableState;

    private String deviceType;

    private String createUser;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;

    private String updateUser;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime;

    @TableLogic
    private String deleteFlag;

}
