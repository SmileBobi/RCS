package com.pinai.rcs.factory;

import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.annotation.TaskTypeAnnotation;
import com.pinai.rcs.constant.TaskTypeEnum;
import com.pinai.rcs.service.TaskTypeStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TaskTypeStrategyFactory {

    private static final Map<TaskTypeEnum, TaskTypeStrategy> cache = new ConcurrentHashMap<>();

    public TaskTypeStrategyFactory(List<TaskTypeStrategy> taskTypeStrategies) {
        for (TaskTypeStrategy taskTypeStrategy : taskTypeStrategies) {
            TaskTypeAnnotation annotation = taskTypeStrategy.getClass().getAnnotation(TaskTypeAnnotation.class);
            if (annotation != null) {
                cache.put(annotation.value(), taskTypeStrategy);
            }
        }
    }

    public TaskTypeStrategy getStrategy(String taskType) {
        TaskTypeEnum taskTypeEnum = TaskTypeEnum.getEnumByTaskType(taskType);
        return cache.get(taskTypeEnum);
    }

}
