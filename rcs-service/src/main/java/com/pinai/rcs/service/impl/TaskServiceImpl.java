package com.pinai.rcs.service.impl;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.cache.CacheManager;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.common.lock.LockUtil;
import com.pinai.rcs.common.processor.TransactionPostProcessor;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.converter.SubtaskDtoConverter;
import com.pinai.rcs.converter.TaskDtoConverter;
import com.pinai.rcs.entity.db.*;
import com.pinai.rcs.entity.dto.*;
import com.pinai.rcs.entity.req.QueryExecutionTaskReq;
import com.pinai.rcs.event.eneity.TaskMatchEntity;
import com.pinai.rcs.mapper.TaskMapper;
import com.pinai.rcs.repository.*;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.netty.service.VehicleOperationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.*;

@Service
@Slf4j
public class TaskServiceImpl extends ServiceImpl<TaskMapper, TaskDO> implements TaskService {

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private VehicleRepository vehicleRepository;
    @Autowired
    private TransactionPostProcessor transactionPostProcessor;
    @Autowired
    private ShelfRepository shelfRepository;
    @Autowired
    private SubTaskService subTaskService;
    @Autowired
    private AlgoService algoService;
    @Autowired
    private PointService pointService;
    @Autowired
    private VehicleCurrentRepository vehicleCurrentRepository;
    @Autowired
    private VehicleService vehicleService;
    @Autowired
    private ChargerStrategyService chargerStrategyService;
    @Autowired
    private VehicleOperationService vehicleOperationService;
    @Autowired
    private LockUtil lockUtil;
    @Autowired
    private EventProducer eventProducer;
    @Autowired
    private PointRepository pointRepository;
    @Autowired
    private CacheManager cacheManager;
    @Autowired
    private AmrPointRepository amrPointRepository;

    /**
     * 初始化任务
     */
    private TaskDO initTask() {
        TaskDO task = new TaskDO();
        task.setTaskId(UUID.fastUUID().toString(true));
        task.setStatus(TaskStatusEnum.PENDING.getStatusCode());
        task.setCreateTime(new Date());
        task.setPriority(TaskPriorityEnum.MIDDLE.getPriority());
        task.setTransferType(TaskTransferTypeEnum.DEFAULT.getTransferType());
        return task;
    }

    @Override
    @Transactional
    public TaskDO receiveAgvTask(AgvTaskReceiveDto agvTaskReceiveDto) {
        log.info("创建AGV任务：[ {} ]", agvTaskReceiveDto);
        // 初始化数据
        TaskDO taskDO = this.initTask();
        taskDO = TaskDtoConverter.INSTANCE.agvTaskReceiveDtoToTaskDo(agvTaskReceiveDto, taskDO);
        taskDO.setDeviceType(DeviceTypeEnum.AGV.getDeviceType());
        taskDO.setTaskType(TaskTypeEnum.TRANSIT.getTaskType());
        // 保存任务
        taskRepository.addTask(taskDO);
        // 通知任务匹配
        this.notifyMatchTask();
        return taskDO;
    }

    @Override
    @Transactional
    public TaskDO receiveAmrTransitTask(AmrTaskReceiveDto amrTaskReceiveDto) {
        log.info("创建AMR任务, [ {} ]", amrTaskReceiveDto);
        // 初始化数据
        TaskDO taskDO = this.initTask();
        taskDO = TaskDtoConverter.INSTANCE.amrTaskReceiveDtoToTaskDo(amrTaskReceiveDto, taskDO);
        // 设置终点
        String destinationPointName = amrTaskReceiveDto.getDestinationPointName();
        AmrPoint destinationPoint = amrPointRepository.getPointByPointName(destinationPointName);
        if (destinationPoint == null) {
            log.error("amr 终点 ：{} 不存在", destinationPointName);
            throw new BusinessException(TaskResponseCode.POINT_NOT_EXISTS, destinationPointName);
        }
        taskDO.setDestination(destinationPoint.getId());
        taskDO.setDeviceType(DeviceTypeEnum.AMR.getDeviceType());
        taskDO.setTaskType(TaskTypeEnum.TRANSIT.getTaskType());
        taskDO.setTransferType(TaskTransferTypeEnum.AMR_NOTIFY_LEAVE.getTransferType());
        // 保存主任务
        taskRepository.addTask(taskDO);
        // 创建子任务
        List<SubTaskDO> subTaskList = new ArrayList<>();
        int seq = 1;
        for (int i = 1; i <= amrTaskReceiveDto.getSubTaskList().size(); i++) {
            AmrSubTaskReceiveDto amrSubTaskReceiveDto = amrTaskReceiveDto.getSubTaskList().get(i - 1);
            SubTaskDO subTaskDO = subTaskService.initAmrMoveSubTask(taskDO.getTaskId(), amrSubTaskReceiveDto.getDestinationPointName());
            subTaskDO.setSeq(seq++);
            List<SubtaskGoodsInfo> subtaskGoodsInfoList = SubtaskDtoConverter.INSTANCE.subTaskGoodsInfoListDtoToDo(amrSubTaskReceiveDto.getGoodsInfoList());
            subTaskDO.setGoodsInfo(JSONUtil.toJsonStr(subtaskGoodsInfoList));
            subTaskList.add(subTaskDO);
        }
        if (!subTaskList.get(subTaskList.size() - 1).getDestinationPointName().equals(destinationPointName)) {
            // 添加一个子任务
            SubTaskDO subTaskDO = subTaskService.initAmrMoveSubTask(taskDO.getTaskId(), destinationPointName);
            subTaskDO.setSeq(seq);
            subTaskList.add(subTaskDO);
        }
        subtaskRepository.saveBatch(subTaskList);
        // 通知任务匹配
        this.notifyMatchTask();
        return taskDO;
    }

    @Override
    public void amrSinglePointMove(String pointName) {
        log.info("创建AMR单点移动任务, [ {} ]", pointName);
        // 设置终点
        AmrPoint destinationPoint = amrPointRepository.getPointByPointName(pointName);
        if (destinationPoint == null) {
            log.error("amr 终点 ：{} 不存在", pointName);
            throw new BusinessException(TaskResponseCode.POINT_NOT_EXISTS, pointName);
        }
        // 初始化数据
        TaskDO taskDO = this.initTask();
        taskDO.setMapId(String.valueOf(destinationPoint.getMapId()));
        taskDO.setPriority(1);
        taskDO.setDestinationPointName(pointName);
        taskDO.setDestination(destinationPoint.getId());
        taskDO.setDeviceType(DeviceTypeEnum.AMR.getDeviceType());
        taskDO.setTaskType(TaskTypeEnum.TRANSIT.getTaskType());
        taskDO.setTransferType(TaskTransferTypeEnum.AMR_NOTIFY_LEAVE.getTransferType());
        // 保存主任务
        taskRepository.addTask(taskDO);
        SubTaskDO subTaskDO = subTaskService.initAmrMoveSubTask(taskDO.getTaskId(), pointName);
        subTaskDO.setSeq(1);
        //保存子任务
        subtaskRepository.save(subTaskDO);
        this.notifyMatchTask();
    }

    /**
     * 创建单车移动任务
     * @param aloneMoveTaskReceiveDto
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskDO createAloneMove(AloneMoveTaskReceiveDto aloneMoveTaskReceiveDto) {
        log.info("aloneMoveTaskReceive-创建单车移动任务[ {} ]", aloneMoveTaskReceiveDto);
        // 判断车辆状态
        String vehicleId = aloneMoveTaskReceiveDto.getVehicleId();
        Vehicle vehicle = vehicleRepository.getVehicleByVehicleId(vehicleId);
        this.createAloneMoveTaskCheck(aloneMoveTaskReceiveDto, vehicle);

        // 初始化数据
        TaskDO task = this.initTask();
        task = TaskDtoConverter.INSTANCE.aloneMoveTaskReceiveDtoToTaskDo(aloneMoveTaskReceiveDto, task);
        task.setTaskType(TaskTypeEnum.MOVE.getTaskType());
        task.setPriority(TaskPriorityEnum.HIGHTEST.getPriority());

        // 保存任务
        taskRepository.addTask(task);

        // 如果车辆不是空闲状态的话，需要修改车辆状态为空闲
        if (!VehicleStateInfo.IDLE.equals(vehicle.getState())) {
            int updateVehicleIdleResult = vehicleRepository.updateVehicleState(vehicleId, vehicle.getState(), VehicleStateInfo.IDLE);
            if (updateVehicleIdleResult != 1) {
                log.error("车辆[ {} ]创建单车移动任务失败，修改车辆状态为空闲失败", vehicleId);
                throw new BusinessException(TaskResponseCode.VEHICLE_NON_IDLE);
            }
        }

        //分配执行任务到执行车辆
        boolean assignTaskResult = this.assignTaskToVehicle(vehicleId, task.getTaskId());
        if (!assignTaskResult) {
            log.error("执行车辆[ {} ]执行任务[ {} ]失败", vehicleId, task.getTaskId());
            throw new BusinessException(TaskResponseCode.ASSIGN_TASK_TO_VEHICLE_FAILED);
        }

        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskDO createChargeTask(ChargeTaskReceiveDto chargeTaskReceiveDto) {
        log.info("创建充电任务：[ {} ]", chargeTaskReceiveDto);
        String vehicleId = chargeTaskReceiveDto.getVehicleId();
        Vehicle vehicle = vehicleRepository.getVehicleByVehicleId(vehicleId);
        this.createChargeTaskCheck(chargeTaskReceiveDto, vehicle);

        TaskDO task = this.initTask();
        task = TaskDtoConverter.INSTANCE.chargeTaskReceiveDtoToTaskDo(chargeTaskReceiveDto, task);
        task.setTaskType(TaskTypeEnum.CHARGING.getTaskType());
        task.setPriority(TaskPriorityEnum.HIGHTEST.getPriority());
        taskRepository.addTask(task);

        // 车辆执行任务
        boolean assignTaskResult = this.assignTaskToVehicle(vehicleId, task.getTaskId());
        if (!assignTaskResult) {
            log.error("执行车辆[ {} ]执行任务[ {} ]失败", vehicleId, task.getTaskId());
            throw new BusinessException(TaskResponseCode.ASSIGN_TASK_TO_VEHICLE_FAILED);
        }

        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TaskDO createStopChargeTask(StopChargeTaskReceiveDto stopChargeTaskReceiveDto) {
        log.info("创建停止充电任务：[ {} ]", stopChargeTaskReceiveDto);
        String vehicleId = stopChargeTaskReceiveDto.getVehicleId();
        Vehicle vehicle = vehicleRepository.getVehicleByVehicleId(vehicleId);
        // 寻找休息点
        this.createStopChargeTaskCheck(stopChargeTaskReceiveDto, vehicle);

        TaskDO task = this.initTask();
        task = TaskDtoConverter.INSTANCE.stopChargeTaskReceveiDtoToTaskDo(stopChargeTaskReceiveDto, task);
        task.setTaskType(TaskTypeEnum.STOP_CHARGING.getTaskType());

        taskRepository.addTask(task);

        // 车辆执行任务
        boolean assignTaskResult = this.assignTaskToVehicle(vehicleId, task.getTaskId());
        if (!assignTaskResult) {
            log.error("执行车辆[ {} ]执行任务[ {} ]失败", vehicleId, task.getTaskId());
            throw new BusinessException(TaskResponseCode.ASSIGN_TASK_TO_VEHICLE_FAILED);
        }

        return task;
    }

    /**
     * 创建任务基础校验
     */
    private void createTaskCommonCheck(BaseTaskReceiveDto baseTaskReceiveDto) {
        if (baseTaskReceiveDto.getMapId() == null) {
            throw new BusinessException(TaskResponseCode.CREATE_TASK_MAP_ID_NON_NULL);
        }

        if (baseTaskReceiveDto.getDestination() == null) {
            throw new BusinessException(TaskResponseCode.CREATE_TASK_DESTINATION_NON_NULL);
        }
        // 校验终点是否存在
        PointDO destinationPoint = pointRepository.getPointById(baseTaskReceiveDto.getDestination());
        if (destinationPoint == null) {
            log.error("终点[ {} ]不存在", baseTaskReceiveDto.getDestination());
            throw new BusinessException(TaskResponseCode.POINT_NOT_EXISTS, baseTaskReceiveDto.getDestination());
        }

        if (StrUtil.isBlank(baseTaskReceiveDto.getDeviceType())) {
            throw new BusinessException(TaskResponseCode.CREATE_TASK_DEVICE_TYPE_NON_NULL);
        }
    }

    /**
     * 创建单车移动任务参数校验
     */
    private void createAloneMoveTaskCheck(AloneMoveTaskReceiveDto aloneMoveTaskReceiveDto, Vehicle vehicle) {
        this.createTaskCommonCheck(aloneMoveTaskReceiveDto);
        if (vehicle == null) {
            log.error("车辆[ {} ]创建单车移动任务失败，车辆不存在", aloneMoveTaskReceiveDto.getVehicleId());
            throw new BusinessException(TaskResponseCode.VEHICLE_NOT_EXIST, aloneMoveTaskReceiveDto.getVehicleId());
        }
        if (!StrUtil.equalsAny(vehicle.getState(), VehicleStateInfo.IDLE, VehicleStateInfo.EXECUTING)) {
            log.error("车辆[ {} ]创建单车移动任务失败，当前车辆状态[ {} ]", vehicle.getVehicleId(), vehicle.getState());
            throw new BusinessException(TaskResponseCode.VEHICLE_NON_IDLE);
        }
        if (StrUtil.isNotEmpty(vehicle.getTaskId())) {
            log.error("车辆[ {} ]创建单车移动任务失败，当前车辆正在执行任务，当前任务ID：[ {} ]", vehicle.getVehicleId(), vehicle.getTaskId());
            throw new BusinessException(TaskResponseCode.VEHICLE_NON_IDLE);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pauseTask(PauseTaskDto pauseTaskDto) {
        log.info("暂停任务：[ {} ]", pauseTaskDto);

        // 获取锁
        lockUtil.executeWithLock(pauseTaskDto.getTaskId(), () -> {
            TaskDO task = taskRepository.selectTaskByTaskId(pauseTaskDto.getTaskId());
            // 校验任务状态
            this.taskPauseValidate(task);
            // 暂停任务
            taskRepository.updateTaskState(task.getTaskId(), TaskStatusEnum.PAUSED.getStatusCode());
            // 暂停当前子任务
            subtaskRepository.pauseCurrentSubTask(task.getTaskId());
            // 暂停车辆
            vehicleRepository.updateVehicleState(task.getVehicleId(), VehicleStateInfo.PAUSE);

            // 获取车辆试试状态
            VehicleCurrent vehicleCurrentInfo = vehicleCurrentRepository.getVehicleCurrentInfoById(task.getVehicleId());
            if (VehicleStateInfo.EXECUTING.equals(vehicleCurrentInfo.getState())) {
                // 给车辆发送暂停指令
                boolean pauseVehicleResult = vehicleOperationService.pause(task.getVehicleId());
                if (!pauseVehicleResult) {
                    log.error("向车辆[ {} ]发送暂停指令失败", task.getVehicleId());
                    throw new BusinessException(TaskResponseCode.PAUSE_VEHICLE_FAIL);
                }
            }
            return Boolean.TRUE;
        });

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recoveryTask(RecoveryTaskDto recoveryTaskDto) {
        log.info("恢复任务：[ {} ]", recoveryTaskDto);

        lockUtil.executeWithLock(recoveryTaskDto.getTaskId(), () -> {
            TaskDO task = taskRepository.selectTaskByTaskId(recoveryTaskDto.getTaskId());
            // 校验任务状态
            if (task == null) {
                throw new BusinessException(TaskResponseCode.TASK_NOT_EXISTS, recoveryTaskDto.getTaskId());
            }
            this.recoveryTaskValidate(task);
            // 恢复任务
            taskRepository.updateTaskState(task.getTaskId(), TaskStatusEnum.EXECUTION.getStatusCode());
            // 恢复子任务
            subtaskRepository.recoveryCurrentSubTask(task.getTaskId());
            // 恢复车辆
            vehicleRepository.updateVehicleState(task.getVehicleId(), VehicleStateInfo.EXECUTING);

            VehicleCurrent vehicleCurrentInfo = vehicleCurrentRepository.getVehicleCurrentInfoById(task.getVehicleId());
            if (VehicleStateInfo.PAUSE.equals(vehicleCurrentInfo.getState())) {
                // 给车辆发送恢复指令
                boolean recoveryVehicleResult = vehicleOperationService.recover(task.getVehicleId());
                if (!recoveryVehicleResult) {
                    log.error("向车辆[ {} ]发送恢复指令失败", task.getVehicleId());
                    throw new BusinessException(TaskResponseCode.RECOVERY_VEHICLE_FAIL);
                }
            }


            // 判断小车当前任务是否完成
            Vehicle vehicle = vehicleRepository.getVehicleByVehicleId(task.getVehicleId());
            if (StrUtil.isBlank(vehicle.getSubTaskId())) {
                log.info("车辆[ {} ]当前没有绑定任务", vehicle.getVehicleId());
                this.notifySubTaskComplete(vehicle.getVehicleId());
            }
            return Boolean.TRUE;
        });
        return true;
    }

    @Override
    public boolean cancelTask(CancelTaskDto cancelTaskDto) {
        log.info("取消任务：[ {} ]", cancelTaskDto);
        lockUtil.executeWithLock(cancelTaskDto.getTaskId(), () -> {
            TaskDO task = taskRepository.selectTaskByTaskId(cancelTaskDto.getTaskId());
            // 校验任务状态
            this.taskCancelValidate(task);
            // 取消任务
            int cancelTaskResult = taskRepository.updateTaskState(task.getTaskId(), task.getStatus(), TaskStatusEnum.CANCELED.getStatusCode());
            if (cancelTaskResult < 1) {
                log.error("修改任务状态为取消失败，任务ID：[ {} ]", task.getTaskId());
                throw new BusinessException(TaskResponseCode.CANCEL_TASK_FAILURE);
            }
            return Boolean.TRUE;
        });
        return true;
    }

    private void taskCancelValidate(TaskDO task) {
        if (task == null) {
            log.error("取消任务失败，任务不存在");
            throw new BusinessException(TaskResponseCode.TASK_NOT_EXISTS);
        }
        log.info("执行取消任务流程，任务ID[ {} ]，当前状态[ {} ]", task.getTaskId(), task.getStatus());
        if (!StrUtil.equalsAny(task.getStatus(), TaskStatusEnum.PENDING.getStatusCode(), TaskStatusEnum.ERROR.getStatusCode())) {
            log.error("取消任务失败，当前状态不允许");
            throw new BusinessException(TaskResponseCode.CANCEL_TASK_NOT_ALLOWED);
        }
    }

    private void recoveryTaskValidate(TaskDO task) {
        if (!TaskStatusEnum.PAUSED.getStatusCode().equals(task.getStatus())) {
            log.error("恢复任务[ {} ]失败，任务非暂停状态，当前任务状态：[ {} ]", task.getTaskId(), task.getStatus());
            throw new BusinessException(TaskResponseCode.UNPAUSED_TASK_RECOVERY_FAILED);
        }
        if (StrUtil.isBlank(task.getVehicleId())) {
            log.error("恢复任务[ {} ]失败，没有车辆执行当前任务", task.getVehicleId());
            throw new BusinessException(TaskResponseCode.TASK_VEHICLE_NOT_EXISTS);
        }
    }

    private void createChargeTaskCheck(ChargeTaskReceiveDto chargeTaskReceiveDto, Vehicle vehicle) {
        if (vehicle == null) {
            log.error("车辆[ {} ]创建充电任务失败，车辆不存在", chargeTaskReceiveDto.getVehicleId());
            throw new BusinessException(TaskResponseCode.VEHICLE_NOT_EXIST, chargeTaskReceiveDto.getVehicleId());
        }
        if (!StrUtil.equalsAny(vehicle.getState(), VehicleStateInfo.IDLE, VehicleStateInfo.NEED_CHARGING)) {
            log.error("车辆[ {} ]创建充电任务失败，当前车辆状态[ {} ]", vehicle.getVehicleId(), vehicle.getState());
            throw new BusinessException(TaskResponseCode.VEHICLE_NON_IDLE);
        }
    }

    private void createStopChargeTaskCheck(StopChargeTaskReceiveDto stopChargeTaskReceiveDto, Vehicle vehicle) {
        //this.createTaskCommonCheck(stopChargeTaskReceiveDto);
        if (vehicle == null) {
            log.error("车辆[ {} ]创建停止充电任务失败，车辆不存在", stopChargeTaskReceiveDto.getVehicleId());
            throw new BusinessException(TaskResponseCode.VEHICLE_NOT_EXIST, stopChargeTaskReceiveDto.getVehicleId());
        }
        if (!vehicle.getState().equals(VehicleStateInfo.CHARGING)) {
            log.error("车辆[ {} ]创建停止充电任务失败，当前车辆状态[ {} ]", vehicle.getVehicleId(), vehicle.getState());
            throw new BusinessException(TaskResponseCode.CREATE_TASK_VEHICLE_NON_CHARGE);
        }
    }

    private void taskPauseValidate(TaskDO task) {
        if (task == null) {
            log.error("暂停任务失败，任务[ {} ]不存在", task);
            throw new BusinessException(TaskResponseCode.TASK_NOT_EXISTS);
        }
        log.info("执行暂停任务流程，任务ID[ {} ]，当前状态：[ {} ]", task.getTaskId(), task.getStatus());
        // 充电中的任务不能暂停
        if (TaskTypeEnum.CHARGING.getTaskType().equals(task.getTaskType())) {
            log.error("充电任务[ {} ]不能暂停", task.getTaskId());
            throw new BusinessException(TaskResponseCode.CHARGE_TASK_PAUSE_FAILED);
        }
        if (TaskTypeEnum.STOP_CHARGING.getTaskType().equals(task.getTaskType())) {
            log.error("停止充电任务[ {} ]不能暂停", task.getTaskId());
            throw new BusinessException(TaskResponseCode.STOP_CHARGE_TASK_PAUSE_FAILED);
        }
        if (TaskStatusEnum.PENDING.getStatusCode().equals(task.getStatus())) {
            log.error("任务[ {} ]尚未开始，不能暂停", task.getTaskId());
            throw new BusinessException(TaskResponseCode.IDLE_TASK_PAUSE_FAILED);
        }
        if (TaskStatusEnum.PAUSED.getStatusCode().equals(task.getStatus())) {
            log.error("任务[ {} ]已暂停", task.getTaskId());
            throw new BusinessException(TaskResponseCode.TASK_PAUSED, task.getTaskId());
        }
        if (TaskStatusEnum.CANCELED.getStatusCode().equals(task.getStatus())) {
            log.error("任务[ {} ]已取消", task.getTaskId());
            throw new BusinessException(TaskResponseCode.TASK_CANCELED, task.getTaskId());
        }
        if (TaskStatusEnum.ERROR.getStatusCode().equals(task.getStatus())) {
            log.error("任务[ {} ]异常，不能暂停", task.getTaskId());
            throw new BusinessException(TaskResponseCode.TASK_ERROR, task.getTaskId());
        }
        if (TaskStatusEnum.COMPLETED.getStatusCode().equals(task.getStatus())) {
            log.error("任务[ {} ]已经完成，不能暂停", task.getTaskId());
            throw new BusinessException(TaskResponseCode.TASK_COMPLETE, task.getTaskId());
        }
    }

    private void notifyMatchTask() {
        transactionPostProcessor.afterCommit(this::matchTask);
    }

    @Override
    public void matchTask() {
        TaskMatchEntity taskMatchEntity = new TaskMatchEntity();
        log.info("事务执行完成后，执行车辆匹配");
        eventProducer.post(IdentifierConstant.TASK_MATCH, taskMatchEntity);
    }

    @Override
    public void executeTask(String vehicleId) {
        log.info("通知任务执行车辆[ {} ]", vehicleId);
        transactionPostProcessor.afterCommit(() ->eventProducer.post(IdentifierConstant.TASK_EXECUTE, vehicleId));
    }

    /**
     * 分配执行任务到执行车辆
     * @param vehicleId 车辆ID
     * @param taskId    任务ID
     * @return
     */
    @Override
    @Transactional(rollbackFor = {Exception.class})
    public boolean assignTaskToVehicle(String vehicleId, String taskId) {
        log.info("分配车辆[ {} ]绑定执行任务Id[ {} ]", vehicleId, taskId);
        // 修改车辆状态为执行中
        int updateVehicleResult = vehicleRepository.assignTaskToVehicle(vehicleId, taskId);
        if (updateVehicleResult != 1) {
            log.error("分配车辆[ {} ]，任务ID：[ {} ]，修改车辆信息失败", vehicleId, taskId);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }

        // 修改任务信息为执行中
        int updateTaskResult = taskRepository.assignTaskToVehicle(taskId, vehicleId);
        if (updateTaskResult != 1) {
            log.error("分配车辆[ {} ]，任务ID：[ {} ]，修改任务信息失败", vehicleId, taskId);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }

        // 修改货架状态为执行中
        TaskDO taskDO = taskRepository.selectTaskByTaskId(taskId);
        if (StrUtil.isNotBlank(taskDO.getShelfCode())) {
            int updateShelfResult = shelfRepository.assignTaskToShelf(taskId, taskDO.getShelfCode());
            if (updateShelfResult != 1) {
                log.error("分配货架[ {} ]，任务ID：[ {} ]，修改货架信息失败", taskDO.getShelfCode(), taskId);
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                return false;
            }
        }

        // 通知任务执行
        executeTask(vehicleId);
        return true;
    }

    @Override
    public PageResult<TaskQueryResult> taskQuery(TaskQueryDto taskQueryDto) {
        IPage<TaskDO> taskQueryResult = taskRepository.selectPage(taskQueryDto);
        List<TaskQueryResult> resultList = new ArrayList<>();
        for (TaskDO taskDO : taskQueryResult.getRecords()) {
            TaskQueryResult task = TaskDtoConverter.INSTANCE.taskQueryResultDoToDto(taskDO);
            task.setTaskTypeDesc(TaskTypeEnum.getDescByType(task.getTaskType()));
            task.setTaskStatusDesc(TaskStatusEnum.getDescByStatus(task.getStatus()));
            task.setDeviceTypeDesc(DeviceTypeEnum.getDescByDeviceType(task.getDeviceType()));
            task.setPriorityDesc(TaskPriorityEnum.getDescriptionByPriority(task.getPriority()));
            resultList.add(task);
        }
        return new PageResult<>(taskQueryResult.getTotal(), resultList);
    }

    @Override
    public TaskStatusNumDto taskStatusNumQuery(TaskQueryDto taskQueryDto) {
        Map<String, Long> resultMap = taskRepository.distinctStatusNum(taskQueryDto);
        Long pendingTaskNum = MapUtil.getLong(resultMap, TaskStatusEnum.PENDING.getStatusCode(), 0L);
        Long executingTaskNum = MapUtil.getLong(resultMap, TaskStatusEnum.EXECUTION.getStatusCode(), 0L);
        Long pauseTaskNum = MapUtil.getLong(resultMap, TaskStatusEnum.PAUSED.getStatusCode(), 0L);
        Long errorTaskNum = MapUtil.getLong(resultMap, TaskStatusEnum.ERROR.getStatusCode(), 0L);
        return TaskStatusNumDto.builder()
                .pendingTaskNum(pendingTaskNum)
                .executingTaskNum(executingTaskNum)
                .pauseTaskNum(pauseTaskNum)
                .errorTaskNum(errorTaskNum)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void notifySubTaskComplete(String vehicleId) {
        log.info("车辆[ {} ]当前子任务执行完成", vehicleId);
        Vehicle vehicle = vehicleRepository.getVehicleByVehicleId(vehicleId);
        log.info("车辆[ {} ]，当前任务ID[ {} ]，当前子任务ID[ {} ]", vehicle.getVehicleId(), vehicle.getTaskId(), vehicle.getSubTaskId());
        VehicleCurrent vehicleCurrentInfo = vehicleCurrentRepository.getVehicleCurrentInfoById(vehicleId);

        // 获取车辆任务
        String taskId = vehicle.getTaskId();

        lockUtil.executeWithLock(taskId, () -> {
            // 获取车辆当前任务
            TaskDO taskDO = taskRepository.selectTaskByTaskId(taskId);
            if (taskDO == null) {
                log.error("车辆当前任务[ {} ]没有找到", taskId);
                return Boolean.FALSE;
            }
            // 如果任务已经被暂停，则需要先执行恢复流程
            if (TaskStatusEnum.PAUSED.getStatusCode().equals(taskDO.getStatus())) {
                log.warn("任务[ {} ] 已经被暂停，但任务已经完成，需要重新恢复车辆[ {} ]", taskDO.getTaskId(), vehicleId);
                this.recoveryTask(RecoveryTaskDto.builder().taskId(taskId).build());
            } else if (TaskStatusEnum.COMPLETED.getStatusCode().equals(taskDO.getStatus())) {
                log.warn("任务[ {} ] 已经完成", taskId);
                return Boolean.TRUE;
            }
            List<SubTaskDO> subTaskList = subtaskRepository.querySubTasksByTaskId(taskId);

            // 是否最后一个子任务
            boolean isLastSubTask = false;
            // 修改子任务完成
            int subTaskNum = subTaskList.size();
            for (int i = 0; i < subTaskNum; i++) {
                SubTaskDO subTask = subTaskList.get(i);
                if (subTask.getSubtaskId().equals(vehicle.getSubTaskId())) {
                    updateSubTaskComplete(subTask);
                    isLastSubTask = i == subTaskNum - 1;
                }
            }

            if (isLastSubTask) {
                updateTaskComplete(taskDO);
                updateVehicleTaskComplete(vehicle);
                if (TaskTypeEnum.CHARGING.getTaskType().equals(taskDO.getTaskType())) {
                    vehicleRepository.updateVehicleState(vehicleId, VehicleStateInfo.CHARGING);
                } else if (chargerStrategyService.isMeetChargingConditions(vehicleId)) {
                    log.info("车辆[ {} ]执行任务[ {} ]完成，需要充电，修改为待充电状态", vehicle.getVehicleId(), vehicle.getTaskId());
                    vehicleService.updateVehicleState(vehicleId, VehicleStateInfo.NEED_CHARGING);
                } else {
                    log.info("车辆[ {} ]最后一个任务执行完成，重新进行车辆匹配", vehicleId);
                    notifyMatchTask();
                }
                return Boolean.TRUE;
            }

            // 搬运任务
            if (TaskTypeEnum.TRANSIT.getTaskType().equals(taskDO.getTaskType())
                    && TaskTransferTypeEnum.AGV_CANNOT_LEAVE.getTransferType().equals(taskDO.getTransferType())) {
                // 车辆实时点
                PointDO vehiclePoint = pointService.getPointByVehicle(vehicleCurrentInfo.getX(), vehicleCurrentInfo.getY(), vehicleCurrentInfo.getAngle());
                // 如果已经到达了终点
                if (vehiclePoint.getId().equals(taskDO.getDestination())) {
                    // 搬运任务到达终点后，需要等待通知完成方可离开
                    return Boolean.TRUE;
                }
            }

            // 其他情况，通知子任务执行
            executeTask(vehicleId);
            return Boolean.TRUE;
        });
    }

    @Override
    public TaskDO getTaskInfo(String taskId) {
        LambdaQueryWrapper<TaskDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskDO::getTaskId, taskId);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public void modifyPriority(ModifyTaskPriorityDto modifyTaskPriorityDto) {
        taskRepository.updateTasksPriority(modifyTaskPriorityDto.getTaskIds(), modifyTaskPriorityDto.getPriority());
    }

    private void updateSubTaskComplete(SubTaskDO subTask) {
        subtaskRepository.updateSubTaskComplete(subTask.getSubtaskId());
    }

    private void updateTaskComplete(TaskDO task) {
        if (StrUtil.isNotBlank(task.getShelfCode())) {
            shelfRepository.updateTaskComplete(task.getShelfCode());
        }
        taskRepository.updateTaskComplete(task.getTaskId());
    }

    private void updateVehicleTaskComplete(Vehicle vehicle) {
        vehicleRepository.updateVehicleTaskComplete(vehicle.getVehicleId());
    }

    @Override
    public String getTaskOperationStatus(String deviceType) {
        String taskStatus = cacheManager.get(CacheKeyPrefixEnum.TASK_OPERATION_STATUS.getCacheKey(deviceType));
        return StrUtil.isBlank(taskStatus) ? TaskOperationStatusEnum.EXECUTING.getStatus() : taskStatus;
    }

    @Override
    public void changeTaskOperationStatus(String deviceType, String taskOperationStatus) {
        cacheManager.set(CacheKeyPrefixEnum.TASK_OPERATION_STATUS.getCacheKey(deviceType), taskOperationStatus);
        if (TaskOperationStatusEnum.EXECUTING.getStatus().equals(taskOperationStatus)) {
            TaskMatchEntity taskMatchEntity = new TaskMatchEntity();
            eventProducer.post(IdentifierConstant.TASK_MATCH, taskMatchEntity);
        }
    }

    @Override
    public Boolean queryExecutionTask(QueryExecutionTaskReq queryExecutionTaskReq) {
        LambdaQueryWrapper<TaskDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskDO::getMapId,queryExecutionTaskReq.getMapId().toString());
        queryWrapper.eq(TaskDO::getDeviceType,queryExecutionTaskReq.getDeviceType());
        queryWrapper.ne(TaskDO::getStatus,TaskStatusEnum.CANCELED.getStatusCode());
        queryWrapper.ne(TaskDO::getStatus,TaskStatusEnum.COMPLETED.getStatusCode());
        queryWrapper.ne(TaskDO::getStatus,TaskStatusEnum.ERROR.getStatusCode());
        List<TaskDO> taskDOS = baseMapper.selectList(queryWrapper);
        if(taskDOS.size() > 0){
            return false;
        }
        return true;
    }
}
