package com.pinai.rcs.service.impl;

import com.pinai.rcs.annotation.TaskTypeAnnotation;
import com.pinai.rcs.constant.TaskTypeEnum;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.factory.DeviceTypeStrategyFactory;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.service.DeviceTaskStrategy;
import com.pinai.rcs.service.SubTaskService;
import com.pinai.rcs.service.TaskTypeStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@TaskTypeAnnotation(TaskTypeEnum.CHARGING)
public class ChargeTaskStrategy implements TaskTypeStrategy {

    @Autowired
    private SubTaskService subTaskService;
    @Autowired
    private SubtaskRepository subtaskRepository;

    @Override
    public List<SubTaskDO> splitTask(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        DeviceTaskStrategy deviceTaskStrategy = DeviceTypeStrategyFactory.getStrategy(vehicleAlgDto.getDeviceType());
        List<SubTaskDO> subTaskList = deviceTaskStrategy.chargeTaskSplit(vehicleAlgDto, task);
        // 保存子任务
        subtaskRepository.saveBatch(subTaskList);
        return subTaskList;
    }
}
