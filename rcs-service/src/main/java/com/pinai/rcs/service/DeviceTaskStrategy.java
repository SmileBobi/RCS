package com.pinai.rcs.service;

import cn.hutool.core.lang.UUID;
import com.pinai.rcs.constant.SubTaskTypeEnum;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.VehicleAlgDto;

import java.util.Date;
import java.util.List;

/**
 * 设备任务策略接口
 */
public interface DeviceTaskStrategy {

    List<SubTaskDO> splitTransitTask(VehicleAlgDto vehicleAlgDto, TaskDO task);

    void moveTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO);

    void chargeTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO);

    List<SubTaskDO> chargeTaskSplit(VehicleAlgDto vehicleAlgDto, TaskDO taskDO);

    void stopChargeTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO);

    List<SubTaskDO> stopChargeTaskSplit(VehicleAlgDto vehicleAlgDto, TaskDO taskDO);

}
