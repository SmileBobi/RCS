package com.pinai.rcs.event.handler;

import com.pinai.rcs.common.event.EventConsume;
import com.pinai.rcs.common.event.EventHandler;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.event.eneity.TaskAssignEntity;
import com.pinai.rcs.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * eventBus任务分配监听
 */
@Slf4j
@Component
@EventConsume(identifier = IdentifierConstant.TASK_ASSIGN)
public class TaskAssignHandler implements EventHandler<TaskAssignEntity> {

    @Autowired
    private TaskService taskService;

    @Override
    public boolean process(TaskAssignEntity taskAssignEntity) {
        return taskService.assignTaskToVehicle(taskAssignEntity.getVehicleId(), taskAssignEntity.getTaskId());
    }
}
