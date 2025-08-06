package com.pinai.rcs.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.constant.TaskTypeEnum;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.mapper.SubtaskMapper;
import com.pinai.rcs.repository.SubtaskRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Repository
public class SubtaskRepositoryImpl extends ServiceImpl<SubtaskMapper, SubTaskDO> implements SubtaskRepository {

    @Resource
    private SubtaskMapper subtaskMapper;

    @Override
    public int addSubtask(SubTaskDO subTaskDO) {
        return subtaskMapper.insert(subTaskDO);
    }

    @Override
    public List<SubTaskDO> querySubTasksByTaskId(String taskId) {
        LambdaQueryWrapper<SubTaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SubTaskDO::getTaskId, taskId);
        return subtaskMapper.selectList(wrapper);
    }

    @Override
    public SubTaskDO getSubTaskBySubTaskId(String subTaskId) {
        LambdaQueryWrapper<SubTaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(SubTaskDO::getSubtaskId, subTaskId);
        return subtaskMapper.selectOne(wrapper);
    }

    /**
     * 修改子任务状态
     * @param subTaskId
     * @param vehicleId
     * @return
     */
    @Override
    public int execSubTask(String subTaskId, String vehicleId) {
        LambdaUpdateWrapper<SubTaskDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(SubTaskDO::getSubtaskId, subTaskId);
        wrapper.eq(SubTaskDO::getStatus, TaskStatusEnum.PENDING.getStatusCode());
        wrapper.set(SubTaskDO::getVehicleId, vehicleId);
        wrapper.set(SubTaskDO::getStatus, TaskStatusEnum.EXECUTION.getStatusCode());
        wrapper.set(SubTaskDO::getStartTime, new Date());
        return subtaskMapper.update(null, wrapper);
    }

    @Override
    public int updateSubTaskComplete(String subTaskId) {
        LambdaUpdateWrapper<SubTaskDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(SubTaskDO::getSubtaskId, subTaskId);
        updateWrapper.set(SubTaskDO::getStatus, TaskStatusEnum.COMPLETED.getStatusCode());
        updateWrapper.set(SubTaskDO::getFinishTime, new Date());
        return subtaskMapper.update(null, updateWrapper);
    }

    @Override
    public int updateSubTaskStatus(String subTaskId, String oldStatus, String newStatus) {
        LambdaUpdateWrapper<SubTaskDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(SubTaskDO::getSubtaskId, subTaskId);
        updateWrapper.eq(SubTaskDO::getStatus, oldStatus);
        updateWrapper.set(SubTaskDO::getStatus, newStatus);
        return subtaskMapper.update(null, updateWrapper);
    }

    @Override
    public List<SubTaskDO> getExecutionSubTask(Long pointId) {
        LambdaUpdateWrapper<SubTaskDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(SubTaskDO::getStatus, TaskStatusEnum.EXECUTION.getStatusCode());
        updateWrapper.eq(SubTaskDO::getDestination, pointId);
        return subtaskMapper.selectList(updateWrapper);
    }

    @Override
    public int pauseCurrentSubTask(String taskId) {
        LambdaUpdateWrapper<SubTaskDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(SubTaskDO::getTaskId, taskId);
        wrapper.eq(SubTaskDO::getStatus, TaskStatusEnum.EXECUTION.getStatusCode());
        wrapper.set(SubTaskDO::getStatus, TaskStatusEnum.PAUSED.getStatusCode());
        return subtaskMapper.update(null, wrapper);
    }

    @Override
    public int recoveryCurrentSubTask(String taskId) {
        LambdaUpdateWrapper<SubTaskDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(SubTaskDO::getTaskId, taskId);
        wrapper.eq(SubTaskDO::getStatus, TaskStatusEnum.PAUSED.getStatusCode());
        wrapper.set(SubTaskDO::getStatus, TaskStatusEnum.EXECUTION.getStatusCode());
        return subtaskMapper.update(null, wrapper);
    }
}
