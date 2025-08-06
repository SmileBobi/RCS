package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.ListUtil;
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

import java.util.List;

@Component
@TaskTypeAnnotation(TaskTypeEnum.MOVE)
public class MoveTaskStrategy implements TaskTypeStrategy {

    @Autowired
    private SubTaskService subTaskService;
    @Autowired
    private SubtaskRepository subtaskRepository;

    @Override
    public List<SubTaskDO> splitTask(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        SubTaskDO subTaskDO = subTaskService.initMoveSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), null, vehicleAlgDto.getPointInfo().getId(), task.getDestination());
        subTaskDO.setSeq(1);
        subtaskRepository.addSubtask(subTaskDO);
        return ListUtil.toList(subTaskDO);
    }
}
