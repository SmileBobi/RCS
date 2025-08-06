package com.pinai.rcs.service;

import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.BaseTaskReceiveDto;
import com.pinai.rcs.entity.dto.VehicleAlgDto;

import java.util.List;

public interface TaskTypeStrategy {

    List<SubTaskDO> splitTask(VehicleAlgDto vehicleAlgDto, TaskDO task);

}
