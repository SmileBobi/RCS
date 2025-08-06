package com.pinai.rcs.service;

import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.*;
import com.pinai.rcs.entity.req.QueryExecutionTaskReq;

public interface TaskService {

    /**
     * 创建 AGV 任务
     *
     * @return
     */
    TaskDO receiveAgvTask(AgvTaskReceiveDto agvTaskReceiveDto);

    /**
     * 创建 AMR 任务
     *
     * @return
     */
    TaskDO receiveAmrTransitTask(AmrTaskReceiveDto amrTaskReceiveDto);

    /**
     * 创建单车移动任务
     *
     * @return
     */
    TaskDO createAloneMove(AloneMoveTaskReceiveDto aloneMoveTaskReceiveDto);

    /**
     * 创建充电任务
     */
    TaskDO createChargeTask(ChargeTaskReceiveDto chargeTaskReceiveDto);

    /**
     * 创建停止充电任务
     */
    TaskDO createStopChargeTask(StopChargeTaskReceiveDto stopChargeTaskReceiveDto);

    /**
     * 暂停任务
     */
    boolean pauseTask(PauseTaskDto pauseTaskDto);

    /**
     * 恢复任务
     */
    boolean recoveryTask(RecoveryTaskDto recoveryTaskDto);

    /**
     * 取消任务
     */
    boolean cancelTask(CancelTaskDto cancelTaskDto);

    /**
     * 匹配任务
     */
    void matchTask();

    /**
     * 分配执行任务到执行车辆
     *
     * @param vehicleId 车辆ID
     * @param taskId    任务ID
     * @return 分配任务是否成功
     */
    boolean assignTaskToVehicle(String vehicleId, String taskId);

    /**
     * 指定车辆 ID 执行任务
     *
     * @param vehicleId
     */
    void executeTask(String vehicleId);

    /**
     * 任务查询
     *
     * @param taskQueryDto 任务查询入参
     * @return 任务查询返回参数
     */
    PageResult<TaskQueryResult> taskQuery(TaskQueryDto taskQueryDto);

    /**
     * 不同任务类型数量查询
     *
     * @param taskQueryDto 任务查询入参
     * @return 不同任务状态返回参数
     */
    TaskStatusNumDto taskStatusNumQuery(TaskQueryDto taskQueryDto);

    /**
     * 通知指定车辆当前子任务完成
     *
     * @param vehicleId 车辆ID
     */
    void notifySubTaskComplete(String vehicleId);

    /**
     * 修改任务优先级
     */
    void modifyPriority(ModifyTaskPriorityDto modifyTaskPriorityDto);

    /**
     * 查询任务信息
     * @param taskId 主任务id
     * @return
     */
    TaskDO getTaskInfo(String taskId);

    /**
     * 获取任务处理状态
     *   0 : 任务处理中
     *   1 : 任务暂停
     *   2 : 系统急停
     * @param deviceType
     */
    String getTaskOperationStatus(String deviceType);

    /**
     * 修改任务操作状态
     */
    void changeTaskOperationStatus(String deviceType, String taskOperationStatus);

    /**
     * 查询当前地图是否有任务
     * @param queryExecutionTaskReq 查询参数
     * @return
     */
    Boolean queryExecutionTask(QueryExecutionTaskReq queryExecutionTaskReq);

    /**
     * amr单点移动
     *
     * @param pointName 点的名字
     */
    void amrSinglePointMove(String pointName);
}
