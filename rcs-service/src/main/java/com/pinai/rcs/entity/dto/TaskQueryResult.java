package com.pinai.rcs.entity.dto;

import com.pinai.rcs.entity.db.TaskDO;
import lombok.Data;

@Data
public class TaskQueryResult extends TaskDO {

    /**
     * 任务状态描述
     */
    private String taskStatusDesc;

    /**
     * 任务类型描述
     */
    private String taskTypeDesc;

    /**
     * 设备类型描述
     */
    private String deviceTypeDesc;

    private String priorityDesc;

}
