package com.pinai.rcs.event.handler;

import com.pinai.rcs.common.event.EventConsume;
import com.pinai.rcs.common.event.EventHandler;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.factory.TaskTypeStrategyFactory;
import com.pinai.rcs.repository.ChargerRepository;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.repository.TaskRepository;
import com.pinai.rcs.repository.VehicleRepository;
import com.pinai.rcs.service.AlgoService;
import com.pinai.rcs.service.RoutePlanService;
import com.pinai.rcs.service.TaskExecuteService;
import com.pinai.rcs.service.TaskService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * eventBus任务执行监听
 */
@Component
@Slf4j
@EventConsume(identifier = IdentifierConstant.TASK_EXECUTE)
public class TaskExecuteHandler implements EventHandler<String> {

    @Autowired
    private TaskExecuteService taskExecuteService;

    @Override
    public boolean process(String vehicleId) {
        log.info("eventBus-车辆任务执行方法");
        try {
            return taskExecuteService.taskExecute(vehicleId);
        } catch (Exception e) {
            log.error("任务执行出错", e);
            return false;
        }
    }
}
