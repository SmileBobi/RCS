package com.pinai.rcs.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.SubTaskDO;

import java.util.List;

public interface SubtaskRepository extends IService<SubTaskDO> {

    int addSubtask(SubTaskDO subTaskDO);

    List<SubTaskDO> querySubTasksByTaskId(String taskId);

    SubTaskDO getSubTaskBySubTaskId(String subTaskId);

    int execSubTask(String subTaskId, String vehicleId);

    int updateSubTaskComplete(String subTaskId);

    int updateSubTaskStatus(String subTaskId, String oldStatus, String newStatus);

    /**
     * 根据指定终点获取执行中的子任务
     *
     * @param pointId 点ID
     * @return
     */
    List<SubTaskDO> getExecutionSubTask(Long pointId);

    /**
     * 暂停指定 taskId 的当前正在执行的子任务
     *
     * @param taskId 主任务ID
     * @return
     */
    int pauseCurrentSubTask(String taskId);

    /**
     * 恢复指定 taskId 任务中被暂停的子任务
     *
     * @param taskId 主任务ID
     * @return
     */
    int recoveryCurrentSubTask(String taskId);

}
