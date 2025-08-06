package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskTypeEnum {

    TRANSIT("01", "搬运任务"),
    MOVE("10", "单车移动"),
    CHARGING("11", "充电任务"),
    STOP_CHARGING("12", "停止充电任务")
    ;

    private String taskType;
    private String description;

    public static TaskTypeEnum getEnumByTaskType(String taskType) {
        for (TaskTypeEnum taskTypeEnum : TaskTypeEnum.values()) {
            if (taskTypeEnum.getTaskType().equals(taskType)) {
                return taskTypeEnum;
            }
        }
        return null;
    }

    public static String getDescByType(String taskType) {
        TaskTypeEnum taskTypeEnum = getEnumByTaskType(taskType);
        return taskTypeEnum == null ? null : taskTypeEnum.getDescription();
    }

}
