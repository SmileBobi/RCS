package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@TableName(value = "t_task")
@Data
public class TaskDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskId;

    private String mapId;

    private String shelfCode;

    private Long destination;

    private String destinationPointName;

    private String deviceType;

    private int priority;

    private String transferType;

    private String taskType;

    private String status;

    private String vehicleId;

    private Date createTime;

    private Date updateTime;

    private Date startTime;

    private Date finishTime;

}
