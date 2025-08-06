package com.pinai.rcs.event.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.pinai.rcs.common.event.EventConsume;
import com.pinai.rcs.common.event.EventHandler;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.constant.ShelfStateEnum;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.dto.AgvTaskAlgDto;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.event.eneity.TaskMatchEntity;
import com.pinai.rcs.service.AlgoService;
import com.pinai.rcs.service.TaskMatchService;
import com.pinai.rcs.service.algo.Hungarian;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * eventBus任务匹配监听
 */
@EventConsume(identifier = IdentifierConstant.TASK_MATCH)
@Component
@Slf4j
public class TaskMatchHandler implements EventHandler<TaskMatchEntity> {

    @Autowired
    private TaskMatchService taskMatchService;

    @Override
    public boolean process(TaskMatchEntity data) {
        log.info("执行车辆匹配方法");
        int matchTaskResult = taskMatchService.taskMatch();
        if (matchTaskResult > 0) {
            log.info("匹配任务数量[ {} ]", matchTaskResult);
        }
        return true;
    }
}
