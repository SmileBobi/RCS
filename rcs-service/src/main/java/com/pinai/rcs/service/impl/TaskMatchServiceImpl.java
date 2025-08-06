package com.pinai.rcs.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.dto.*;
import com.pinai.rcs.event.eneity.TaskAssignEntity;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.service.AlgoService;
import com.pinai.rcs.service.TaskMatchService;
import com.pinai.rcs.service.TaskService;
import com.pinai.rcs.service.algo.Hungarian;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TaskMatchServiceImpl implements TaskMatchService {

    @Autowired
    private AlgoService algoService;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private TaskService taskService;

    @Override
    public int taskMatch() {
        // 查询空闲车辆
        List<VehicleAlgDto> idleVehicles = algoService.getIdleVehicles();
        log.info("获取到车辆列表[ {} ]", JSONUtil.toJsonStr(idleVehicles));
        // 删除没有实时信息的车辆
        idleVehicles.removeIf(vehicle -> !VehicleStateInfo.IDLE.equals(vehicle.getState())
                || ObjectUtil.hasNull(vehicle.getX(), vehicle.getY()));
        if (CollectionUtil.isEmpty(idleVehicles)) {
            return 0;
        }

        String agvTaskOperationStatus = taskService.getTaskOperationStatus(DeviceTypeEnum.AGV.getDeviceType());
        int agvMatched = 0;
        // 匹配AGV
        if (TaskOperationStatusEnum.EXECUTING.getStatus().equals(agvTaskOperationStatus)) {
            List<VehicleAlgDto> agvList = idleVehicles.stream().filter(vehicleAlgDto -> DeviceTypeEnum.AGV.getDeviceType().equals(vehicleAlgDto.getDeviceType())).collect(Collectors.toList());
            agvMatched += matchAgvTask(agvList);

        }
        // 匹配AMR
        String amrTaskOperationStatus = taskService.getTaskOperationStatus(DeviceTypeEnum.AMR.getDeviceType());
        int amrMatched = 0;
        if (TaskOperationStatusEnum.EXECUTING.getStatus().equals(amrTaskOperationStatus)) {
            List<VehicleAlgDto> amrList = idleVehicles.stream().filter(vehicleAlgDto -> DeviceTypeEnum.AMR.getDeviceType().equals(vehicleAlgDto.getDeviceType())).collect(Collectors.toList());
            amrMatched += matchAmrTask(amrList);
        }

        return agvMatched + amrMatched;
    }

    private int matchAgvTask(List<VehicleAlgDto> agvVehicles) {
        if (CollectionUtil.isEmpty(agvVehicles)) {
            return 0;
        }
        // 查询待处理任务列表
        List<AgvTaskAlgDto> pendingTaskDOList = algoService.getPendingAgvTasks();
        if (CollectionUtil.isEmpty(pendingTaskDOList)) {
            return 0;
        }

        // 暂不匹配货架有正在执行任务的任务
        pendingTaskDOList.removeIf(pendingTask -> ShelfStateEnum.EXECUTING.getState().equals(pendingTask.getShelfState()));

        // 先匹配货架下的车辆
        this.matchVehicleUnderShelf(pendingTaskDOList, agvVehicles);

        // 执行车辆匹配
        return this.hungarianMatch(agvVehicles, pendingTaskDOList);
    }

    private int matchAmrTask(List<VehicleAlgDto> amrList) {
        if (CollectionUtil.isEmpty(amrList)) {
            return 0;
        }
        // 获取AMR任务
        List<AmrTaskAlgDto> pendingAmrTasks = algoService.getPendingAmrTasks();
        if (CollectionUtil.isEmpty(pendingAmrTasks)) {
            return 0;
        }

        return hungarianMatch(amrList, pendingAmrTasks);
    }

    private int hungarianMatch(List<VehicleAlgDto> vehicleList, List<? extends BaseTaskAlgDto> taskList) {
        if (CollectionUtil.isEmpty(taskList)) {
            log.warn("task match taskList is null");
            return 0;
        }
        List<List<Integer>> costMatrix = this.calculateMatrix(taskList, vehicleList);
        if (CollectionUtil.isEmpty(costMatrix)) {
            log.warn("task match costMatrix is null, no assign remain tasks : {}", taskList);
            return 0;
        }

        // 匈牙利算法
        List<Integer> assignment = new LinkedList<>();
        Hungarian.assign(costMatrix, assignment);
        int matchTaskCount = 0;
        // 分发任务
        for (int i = 0; i < assignment.size(); i++) {
            int assignTaskIndex = assignment.get(i);
            if (assignTaskIndex == -1) {
                continue;
            }
            String vehicleId = vehicleList.get(i).getVehicleId();
            String taskId = taskList.get(assignTaskIndex).getTaskId();
            this.assignTask(vehicleId, taskId);
            matchTaskCount++;
        }
        return matchTaskCount;
    }

    private void assignTask(String vehicleId, String taskId) {
        TaskAssignEntity taskAssignEntity = new TaskAssignEntity(taskId, vehicleId);
        eventProducer.post(IdentifierConstant.TASK_ASSIGN, taskAssignEntity);
    }

    private void matchVehicleUnderShelf(List<AgvTaskAlgDto> taskList, List<VehicleAlgDto> idleVehicles) {
        for (VehicleAlgDto idleVehicle : idleVehicles) {
            Optional<AgvTaskAlgDto> underShelfTaskOptional = taskList.stream()
                    .filter(task -> idleVehicle.getPointInfo().getId().equals(task.getShelfPointId())).findFirst();
            underShelfTaskOptional.ifPresent(agvTaskAlgDto -> assignTask(idleVehicle.getVehicleId(), agvTaskAlgDto.getTaskId()));
        }
    }

    private List<List<Integer>> calculateMatrix(List<? extends BaseTaskAlgDto> taskDOList, List<VehicleAlgDto> idleVehicles) {
        // 获取匹配任务的最大优先级
        int maxPriority = taskDOList.stream().map(BaseTaskAlgDto::getPriority)
                .mapToInt(Integer::valueOf).max().getAsInt();
        List<List<Integer>> costMatrix = new LinkedList<>();
        Iterator<VehicleAlgDto> iterator = idleVehicles.iterator();
        while (iterator.hasNext()) {
            VehicleAlgDto vehicle = iterator.next();
            List<Integer> vec = new LinkedList<>();
            // 获取车辆当前坐标
            if (ObjectUtil.hasNull(vehicle.getX(), vehicle.getY())) {
                log.warn("车辆[ {} ]未获取到标准坐标点，车辆信息：[ {} ]", vehicle.getVehicleId(), vehicle);
                iterator.remove();
                continue;
            }
            // 循环任务列表
            Iterator<? extends BaseTaskAlgDto> taskIterator = taskDOList.iterator();
            while (taskIterator.hasNext()) {
                BaseTaskAlgDto task = taskIterator.next();
                // 获取比较的坐标
                Coordinate coordinate = getCoordinate(task);
                if (ObjectUtil.hasNull(coordinate, coordinate.getX(), coordinate.getY())) {
                    continue;
                }
                int vecVal = (maxPriority - task.getPriority()) * 100
                        + manhattanDistance(vehicle.getX(), vehicle.getY(), coordinate.getX(), coordinate.getY());
                vec.add(vecVal);
            }
            costMatrix.add(vec);
        }
        return costMatrix;
    }

    private Coordinate getCoordinate(BaseTaskAlgDto baseTaskAlgDto) {
        if (DeviceTypeEnum.AGV.getDeviceType().equals(baseTaskAlgDto.getDeviceType())) {
            AgvTaskAlgDto agvTaskAlgDto = (AgvTaskAlgDto) baseTaskAlgDto;
            Integer shelfX = agvTaskAlgDto.getShelfX();
            Integer shelfY = agvTaskAlgDto.getShelfY();
            if (shelfX == null || shelfY == null) {
                return null;
            }
            return new Coordinate(shelfX, shelfY);
        } else if (DeviceTypeEnum.AMR.getDeviceType().equals(baseTaskAlgDto.getDeviceType())) {
            AmrTaskAlgDto amrTaskAlgDto = (AmrTaskAlgDto) baseTaskAlgDto;
            List<AmrSubTaskAlgDto> subTaskAlgDtoList = amrTaskAlgDto.getSubTaskAlgDtoList();
            if (CollectionUtil.isEmpty(subTaskAlgDtoList)) {
                return null;
            }
            return new Coordinate(subTaskAlgDtoList.get(0).getDestinationX(), subTaskAlgDtoList.get(0).getDestinationY());
        }
        return null;
    }

    private int manhattanDistance(Integer srcX, Integer srcY, Integer dstX, Integer dstY) {
        return (Math.abs(srcX - dstX) + Math.abs(srcY - dstY)) / 100;
    }
}
