package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskPriorityEnum {

    LOWEST(1, "最低"),
    LOW(3, "低"),
    MIDDLE(5, "中"),
    HIGH(7, "高"),
    HIGHTEST(9, "最高");

    private Integer priority;
    private String descr;

    public static TaskPriorityEnum getEnumByPriority(Integer priority) {
        for (TaskPriorityEnum priorityEnum : TaskPriorityEnum.values()) {
            if (priorityEnum.priority.equals(priority)) {
                return priorityEnum;
            }
        }
        return null;
    }

    public static String getDescriptionByPriority(Integer priority) {
        TaskPriorityEnum taskPriorityEnum = getEnumByPriority(priority);
        return taskPriorityEnum == null ? null : taskPriorityEnum.getDescr();
    }

}
