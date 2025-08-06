package com.pinai.rcs.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.constant.SubTaskTypeEnum;
import com.pinai.rcs.constant.TaskStatusEnum;
import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.RoutePlanInput;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.factory.DeviceTypeStrategyFactory;
import com.pinai.rcs.factory.TaskTypeStrategyFactory;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.repository.*;
import com.pinai.rcs.repository.impl.ShelfRepositoryImpl;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class TaskExecuteServiceImpl implements TaskExecuteService {

    @Autowired
    private AlgoService algoService;
    @Autowired
    private TaskTypeStrategyFactory taskTypeStrategyFactory;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private RoutePlanService routePlanService;
    @Autowired
    private ChargerRepository chargerRepository;
    @Autowired
    private VehicleOperationService vehicleOperationService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private ShelfRepository shelfRepository;

    @Override
    public boolean taskExecute(String vehicleId) {
        log.info("车辆[ {} ]开始执行任务", vehicleId);
        // 车辆执行首先校验车辆信息
        VehicleAlgDto vehicleInfo = algoService.getVehicleInfo(vehicleId);
        if (!this.checkVehicleState(vehicleInfo)) {
            log.warn("车辆[ {} ]信息有误，不能执行任务，车辆信息[ {} ]", vehicleInfo.getVehicleId(), vehicleInfo);
            return true;
        }
        // 获取主任务
        TaskDO task = taskRepository.selectTaskByTaskId(vehicleInfo.getTaskId());

        // 获取车辆子任务
        List<SubTaskDO> subTaskList;
        if (StrUtil.isBlank(vehicleInfo.getSubTaskId())) {
            // 第一次执行任务
            // 1.拆分保存子任务
            subTaskList = this.splitTask(vehicleInfo, task);
        } else {
            subTaskList = subtaskRepository.querySubTasksByTaskId(vehicleInfo.getTaskId());
        }
        // 获取子任务执行
        Optional<SubTaskDO> nextPendingSubTaskOptional = subTaskList.stream()
                .filter(subTask -> TaskStatusEnum.PENDING.getStatusCode().equals(subTask.getStatus()))
                .sorted(Comparator.comparing(SubTaskDO::getSeq))
                .findFirst();
        // 如果有需要执行的子任务，继续执行下一个任务
        nextPendingSubTaskOptional.ifPresent(subTaskDO -> executeTask(vehicleInfo, subTaskDO));
        return true;
    }

    private List<SubTaskDO> splitTask(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        // 根据不同的任务类型来拆分
        TaskTypeStrategy typeStrategy = taskTypeStrategyFactory.getStrategy(task.getTaskType());
        return typeStrategy.splitTask(vehicleAlgDto, task);
    }

    private void executeTask(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO) {
        // 根据子任务执行不同的流程
        SubTaskTypeEnum subTaskTypeEnum = SubTaskTypeEnum.getEnumByType(subTaskDO.getTaskType());
        if (subTaskTypeEnum == null) {
            log.error("车辆[ {} ]执行子任务[ {} ]失败，未知的子任务类型[ {} ]",
                    vehicleAlgDto.getVehicleId(), subTaskDO.getSubtaskId(), subTaskDO.getTaskType());
            return;
        }
        // 修改子任务状态
        subtaskRepository.execSubTask(subTaskDO.getSubtaskId(), vehicleAlgDto.getVehicleId());
        // 修改车辆信息
        vehicleRepository.updateSubTaskInfo(vehicleAlgDto.getVehicleId(), subTaskDO.getSubtaskId());
        DeviceTaskStrategy deviceTaskStrategy = DeviceTypeStrategyFactory.getStrategy(vehicleAlgDto.getDeviceType());
        switch (subTaskTypeEnum) {
            // 移动指令
            case MOVE:
                deviceTaskStrategy.moveTaskExecute(vehicleAlgDto, subTaskDO);
                break;
            // 顶升货架
            case LIFT:
                // 查询货架信息
                Shelf shelfInfo = shelfRepository.getShelfByShelfCode(subTaskDO.getShelfId());
                // 给车辆发送顶升指令
                this.execLiftTask(shelfInfo.getQrCode(), vehicleAlgDto.getVehicleId());
                break;
            // 放下货架
            case LAY_DOWN:
                // 查询货架信息
                Shelf shelfInfoDown = shelfRepository.getShelfByShelfCode(subTaskDO.getShelfId());
                // 给车辆发送放下指令
                this.execLayDownTask(vehicleAlgDto.getVehicleId(), shelfInfoDown.getQrCode());
                break;
            case CHARGE:
                // 根据终点获取充电桩
                deviceTaskStrategy.chargeTaskExecute(vehicleAlgDto, subTaskDO);
                break;
            case STOP_CHARGE:
                deviceTaskStrategy.stopChargeTaskExecute(vehicleAlgDto, subTaskDO);
                break;
            default:
                log.error("车辆[ {} ]执行子任务[ {} ]失败，未知的子任务类型[ {} ]",
                        vehicleAlgDto.getVehicleId(), subTaskDO.getSubtaskId(), subTaskDO.getTaskType());
                break;
        }
    }

    private void execLiftTask(String shelfCode, String vehicleId) {
        vehicleOperationService.liftUp(shelfCode, vehicleId);
    }

    private void execLayDownTask(String vehicleId, String shelfQrCode) {
        vehicleOperationService.putDown(vehicleId, shelfQrCode);
    }

    /**
     * TODO:校验车辆状态，如果可以执行任务，则返回 true，否则返回 false
     *
     * @param vehicleAlgDto 车辆信息
     */
    private boolean checkVehicleState(VehicleAlgDto vehicleAlgDto) {
        return true;
    }
}
