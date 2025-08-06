package com.pinai.rcs.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.constant.TaskTransferTypeEnum;
import com.pinai.rcs.entity.db.Charger;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.RoutePlanInput;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.ChargerRepository;
import com.pinai.rcs.repository.ShelfRepository;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.service.DeviceTaskStrategy;
import com.pinai.rcs.service.RoutePlanService;
import com.pinai.rcs.service.SubTaskService;
import com.pinai.rcs.service.TaskService;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@DeviceTypeAnnotation(DeviceTypeEnum.AGV)
public class AgvTaskStrategy implements DeviceTaskStrategy {

    @Autowired
    private ShelfRepository shelfRepository;
    @Autowired
    private SubTaskService subTaskService;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private RoutePlanService routePlanService;
    @Autowired
    private VehicleOperationService vehicleOperationService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private ChargerRepository chargerRepository;

    @Override
    public List<SubTaskDO> splitTransitTask(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        // 获取车辆当前位置
        Long vehiclePointId = vehicleAlgDto.getPointInfo().getId();
        // 获取货架位置
        Shelf shelfInfo = shelfRepository.getShelfByShelfCode(task.getShelfCode());
        Long shelfPointId = shelfInfo.getPointId();
        // 获取目的地点
        Long destination = task.getDestination();
        // 子任务列表
        List<SubTaskDO> subTaskList = new ArrayList<>();
        int seq = 1;
        // 1.判断车辆位置和货架位置，如果不在一个点，则需要增加移动任务
        if (!vehiclePointId.equals(shelfPointId)) {
            SubTaskDO moveToShelfSubTask = subTaskService.initMoveSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), null, vehiclePointId, shelfPointId);
            moveToShelfSubTask.setSeq(seq++);
            subTaskList.add(moveToShelfSubTask);
        }
        // 2.增加顶升任务
        SubTaskDO liftSubTask = subTaskService.initLiftSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), shelfInfo.getShelfCode(), shelfInfo.getQrCode(), shelfPointId);
        liftSubTask.setSeq(seq++);
        subTaskList.add(liftSubTask);

        // 3.移动货架到终点的任务
        SubTaskDO moveToDestSubTask = subTaskService.initMoveSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), shelfInfo.getShelfCode(), shelfPointId, task.getDestination());
        moveToDestSubTask.setSeq(seq++);
        subTaskList.add(moveToDestSubTask);

        // 4.判断是否需要增加把货架拖回原点的任务
        if (TaskTransferTypeEnum.AGV_CANNOT_LEAVE.getTransferType().equals(task.getTransferType())) {
            SubTaskDO moveToOriginSubTask = subTaskService.initMoveSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), shelfInfo.getShelfCode(), destination, shelfInfo.getInitPointId());
            moveToOriginSubTask.setSeq(seq++);
            subTaskList.add(moveToOriginSubTask);
        }

        // 5.放下货架子任务
        SubTaskDO layDownSubTask = subTaskService.initLayDownSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), shelfInfo.getShelfCode(), vehiclePointId);
        layDownSubTask.setSeq(seq);
        subTaskList.add(layDownSubTask);


        // 保存子任务列表
        subtaskRepository.saveBatch(subTaskList);

        return subTaskList;
    }

    @Override
    public void moveTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTask) {
        log.info("移动任务执行-begin");
        if (ObjectUtil.equals(subTask.getOrigin(), subTask.getDestination())) {
            log.warn("子任务[ {} ]起点[ {} ]和终点[ {} ]相等，直接结束任务",
                    subTask.getSubtaskId(), subTask.getOrigin(), subTask.getDestination());
            taskService.notifySubTaskComplete(vehicleAlgDto.getVehicleId());
            return;
        }
        RoutePlanInput routePlanInput = RoutePlanInput.builder()
                .mapId(vehicleAlgDto.getPointInfo().getMapId())
                .srcPointId(subTask.getOrigin())
                .desPointId(subTask.getDestination())
                .vehicleId(vehicleAlgDto.getVehicleId())
                .underShelf(StrUtil.isNotEmpty(subTask.getShelfId()))
                .build();
        List<Coordinate> path = routePlanService.routePlan(routePlanInput);
        // 保存子任务
        subTask.setPath(JSONUtil.toJsonStr(path));
        subTask.setStatus(TaskStatusEnum.EXECUTION.getStatusCode());
        subtaskRepository.updateById(subTask);
        // 通知车辆
        vehicleOperationService.route(path, vehicleAlgDto.getVehicleId());
        log.info("移动任务执行-end");
    }

    @Override
    public List<SubTaskDO> chargeTaskSplit(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        List<SubTaskDO> subTaskList = new ArrayList<>();
        int seq = 1;
        // 移动任务
        SubTaskDO moveSubTask = subTaskService.initMoveSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), null, vehicleAlgDto.getPointInfo().getId(), task.getDestination());
        moveSubTask.setSeq(seq++);
        subTaskList.add(moveSubTask);
        // 充电任务
        SubTaskDO chargeSubTask = subTaskService.initChargeSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), task.getDestination());
        chargeSubTask.setSeq(seq);
        subTaskList.add(chargeSubTask);
        return subTaskList;
    }

    @Override
    public List<SubTaskDO> stopChargeTaskSplit(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        List<SubTaskDO> subTaskList = new ArrayList<>();
        int seq = 1;
        // 停止充电任务
        SubTaskDO stopChargeSubTask = subTaskService.initStopChargeSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), task.getDestination());
        stopChargeSubTask.setSeq(seq++);
        subTaskList.add(stopChargeSubTask);
        // 移动任务
        SubTaskDO moveSubTask = subTaskService.initMoveSubTask(task.getTaskId(), vehicleAlgDto.getVehicleId(), null, vehicleAlgDto.getPointInfo().getId(), task.getDestination());
        moveSubTask.setSeq(seq++);
        subTaskList.add(moveSubTask);
        return subTaskList;
    }

    @Override
    public void chargeTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO) {
        Charger charger = chargerRepository.getChargerByPointId(subTaskDO.getDestination());
        // 给车辆发送充电指令
        vehicleOperationService.charge(NumberUtil.parseInt(charger.getOrientation()), vehicleAlgDto.getVehicleId());
    }

    @Override
    public void stopChargeTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO) {
        vehicleOperationService.stopCharge(vehicleAlgDto.getVehicleId());
    }
}
