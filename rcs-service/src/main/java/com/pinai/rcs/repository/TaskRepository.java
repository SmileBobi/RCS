package com.pinai.rcs.repository;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.TaskQueryDto;

import java.util.List;
import java.util.Map;

public interface TaskRepository {

    int addTask(TaskDO taskDO);

    /**
     * 获取待处理任务（任务匹配使用）
     */
    List<TaskDO> selectPendingTask();

    /**
     * 获取指定设备类型的待处理任务（任务匹配使用）
     *
     * @param deviceType 设备类型：见 DeviceTypeEnum
     */
    List<TaskDO> selectPendingTask(String deviceType);

    int assignTaskToVehicle(String taskId, String vehicleId);

    IPage<TaskDO> selectPage(TaskQueryDto taskQueryDto);

    Map<String, Long> distinctStatusNum(TaskQueryDto taskQueryDto);

    TaskDO selectTaskByTaskId(String taskId);

    List<TaskDO> selectTasks(List<String> taskIds);

    int updateTaskComplete(String taskId);

    int updateTaskState(String taskId, String state);

    int updateTaskState(String taskId, String oldState, String newState);

    int updateTaskPriority(String taskId, Integer priority);

    int updateTasksPriority(List<String> taskIds, Integer priority);

    /**
     * 按车辆 ID 获取任务
     *
     * @param vehicleId 车辆标识
     * @return {@link TaskDO}
     */
    List<TaskDO> getTaskListByVehicleId(String vehicleId);

}
