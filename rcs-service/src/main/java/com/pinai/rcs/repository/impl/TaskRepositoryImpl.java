package com.pinai.rcs.repository.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.entity.db.DistinctTaskStatusNumDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.TaskQueryDto;
import com.pinai.rcs.mapper.TaskMapper;
import com.pinai.rcs.repository.TaskRepository;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.*;

@Repository
public class TaskRepositoryImpl implements TaskRepository {

    @Resource
    private TaskMapper taskMapper;

    @Override
    public int addTask(TaskDO taskDO) {
        return taskMapper.insert(taskDO);
    }

    @Override
    public List<TaskDO> selectPendingTask() {
        LambdaQueryWrapper<TaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(TaskDO::getStatus, TaskStatusEnum.PENDING.getStatusCode());
        return taskMapper.selectList(wrapper);
    }

    @Override
    public List<TaskDO> selectPendingTask(String deviceType) {
        LambdaQueryWrapper<TaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(TaskDO::getStatus, TaskStatusEnum.PENDING.getStatusCode());
        wrapper.eq(TaskDO::getDeviceType, deviceType);
        return taskMapper.selectList(wrapper);
    }

    /**
     * 修改任务状态
     * @param taskId 任务Id
     * @param vehicleId 小车Id
     * @return
     */
    @Override
    public int assignTaskToVehicle(String taskId, String vehicleId) {
        LambdaUpdateWrapper<TaskDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(TaskDO::getTaskId, taskId);
        wrapper.eq(TaskDO::getStatus, TaskStatusEnum.PENDING.getStatusCode());
        wrapper.set(TaskDO::getStatus, TaskStatusEnum.EXECUTION.getStatusCode());
        wrapper.set(TaskDO::getVehicleId, vehicleId);
        wrapper.set(TaskDO::getStartTime, new Date());
        return taskMapper.update(null, wrapper);
    }

    @Override
    public IPage<TaskDO> selectPage(TaskQueryDto taskQueryDto) {
        LambdaQueryWrapper<TaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StrUtil.isNotBlank(taskQueryDto.getTaskId()), TaskDO::getTaskId, taskQueryDto.getTaskId());
        wrapper.eq(StrUtil.isNotBlank(taskQueryDto.getTaskType()), TaskDO::getTaskType, taskQueryDto.getTaskType());
        wrapper.in(CollectionUtil.isNotEmpty(taskQueryDto.getTaskStatus()), TaskDO::getStatus, taskQueryDto.getTaskStatus());
        wrapper.eq(StrUtil.isNotBlank(taskQueryDto.getShelfId()), TaskDO::getShelfCode, taskQueryDto.getShelfId());
        wrapper.eq(StrUtil.isNotBlank(taskQueryDto.getVehicleId()), TaskDO::getVehicleId, taskQueryDto.getVehicleId());
        wrapper.eq(StrUtil.isNotBlank(taskQueryDto.getDeviceType()), TaskDO::getDeviceType, taskQueryDto.getDeviceType());
        wrapper.between(taskQueryDto.getTaskStartTime1() != null && taskQueryDto.getTaskStartTime2() != null,
                TaskDO::getStartTime, taskQueryDto.getTaskStartTime1(), taskQueryDto.getTaskStartTime2());
        wrapper.orderByDesc(TaskDO::getStatus);
        wrapper.orderByDesc(TaskDO::getPriority);
        wrapper.orderByAsc(TaskDO::getCreateTime);
        IPage<TaskDO> page = new Page(taskQueryDto.getPageNo(), taskQueryDto.getPageSize());
        return taskMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Long> distinctStatusNum(TaskQueryDto taskQueryDto) {
        List<DistinctTaskStatusNumDO> distinctTaskStatusNum = taskMapper.distinctTaskStatusNum(taskQueryDto);
        Map<String, Long> result = new HashMap<>();
        for (DistinctTaskStatusNumDO item : distinctTaskStatusNum) {
            if (StrUtil.isNotBlank(item.getStatus()) && item.getNum() != null) {
                result.put(item.getStatus(), item.getNum());
            }
        }
        return result;
    }

    @Override
    public TaskDO selectTaskByTaskId(String taskId) {
        LambdaQueryWrapper<TaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(TaskDO::getTaskId, taskId);
        return taskMapper.selectOne(wrapper);
    }

    @Override
    public List<TaskDO> selectTasks(List<String> taskIds) {
        LambdaQueryWrapper<TaskDO> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.in(TaskDO::getTaskId, taskIds);
        return taskMapper.selectList(queryWrapper);
    }

    @Override
    public int updateTaskComplete(String taskId) {
        LambdaUpdateWrapper<TaskDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(TaskDO::getTaskId, taskId);
        updateWrapper.set(TaskDO::getStatus, TaskStatusEnum.COMPLETED.getStatusCode());
        updateWrapper.set(TaskDO::getFinishTime, new Date());
        return taskMapper.update(null, updateWrapper);
    }

    @Override
    public int updateTaskState(String taskId, String state) {
        LambdaUpdateWrapper<TaskDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(TaskDO::getTaskId, taskId);
        wrapper.set(TaskDO::getStatus, state);
        return taskMapper.update(null, wrapper);
    }

    @Override
    public int updateTaskState(String taskId, String oldState, String newState) {
        LambdaUpdateWrapper<TaskDO> wrapper = Wrappers.lambdaUpdate();
        wrapper.eq(TaskDO::getTaskId, taskId);
        wrapper.eq(TaskDO::getStatus, oldState);
        wrapper.set(TaskDO::getStatus, newState);
        return taskMapper.update(null, wrapper);
    }

    @Override
    public int updateTaskPriority(String taskId, Integer priority) {
        LambdaUpdateWrapper<TaskDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.eq(TaskDO::getTaskId, taskId);
        updateWrapper.set(TaskDO::getPriority, priority);
        return taskMapper.update(null, updateWrapper);
    }

    @Override
    public int updateTasksPriority(List<String> taskIds, Integer priority) {
        LambdaUpdateWrapper<TaskDO> updateWrapper = Wrappers.lambdaUpdate();
        updateWrapper.in(TaskDO::getTaskId, taskIds);
        updateWrapper.set(TaskDO::getPriority, priority);
        return taskMapper.update(null, updateWrapper);
    }

    @Override
    public List<TaskDO> getTaskListByVehicleId(String vehicleId) {
        LambdaQueryWrapper<TaskDO> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(TaskDO::getVehicleId, vehicleId);
        wrapper.eq(TaskDO::getStatus, TaskStatusEnum.EXECUTION);
        return taskMapper.selectList(wrapper);
    }
}
