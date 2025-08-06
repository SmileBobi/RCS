package com.pinai.rcs.constant;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskStatusEnum {

    PENDING("00", "待处理"),
    EXECUTION("10", "执行中"),
    RE_ROUTE_PLAN("12", "重新路径规划中"),
    COMPLETED("60", "已完成"),
    PAUSED("70", "已暂停"),
    CANCELED("80", "已取消"),
    ERROR("90", "异常");

    private String statusCode;
    private String statusDesc;

    public static TaskStatusEnum getEnumByCode(String taskStatus) {
        for (TaskStatusEnum taskStatusEnum : TaskStatusEnum.values()) {
            if (taskStatusEnum.getStatusCode().equals(taskStatus)) {
                return taskStatusEnum;
            }
        }
        return null;
    }

    public static String getDescByStatus(String taskStatus) {
        TaskStatusEnum taskStatusEnum = getEnumByCode(taskStatus);
        return taskStatusEnum == null ? StrUtil.EMPTY : taskStatusEnum.getStatusDesc();
    }

}
