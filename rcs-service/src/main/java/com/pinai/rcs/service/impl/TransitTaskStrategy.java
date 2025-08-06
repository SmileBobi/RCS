package com.pinai.rcs.service.impl;

import com.pinai.rcs.annotation.TaskTypeAnnotation;
import com.pinai.rcs.constant.TaskTypeEnum;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.factory.DeviceTypeStrategyFactory;
import com.pinai.rcs.service.DeviceTaskStrategy;
import com.pinai.rcs.service.TaskTypeStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@TaskTypeAnnotation(TaskTypeEnum.TRANSIT)
public class TransitTaskStrategy implements TaskTypeStrategy {

    @Autowired
    private DeviceTypeStrategyFactory deviceTypeStrategyFactory;

    @Override
    public List<SubTaskDO> splitTask(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        DeviceTaskStrategy deviceTaskStrategy = DeviceTypeStrategyFactory.getStrategy(task.getDeviceType());
        return deviceTaskStrategy.splitTransitTask(vehicleAlgDto, task);
    }
}
