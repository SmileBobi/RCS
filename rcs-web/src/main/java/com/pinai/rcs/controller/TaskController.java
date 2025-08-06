package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.TaskConverter;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.*;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.entity.resp.TaskQueryResp;
import com.pinai.rcs.entity.resp.TaskStatusNumResp;
import com.pinai.rcs.service.TaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Api(tags = "任务管理")
@RequestMapping(value = "/task")
@Slf4j
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping(value = "agvTaskReceive")
    @ApiOperation(value = "AGV任务下发")
    public RestResponse agvTaskReceive(@RequestBody @Validated AgvTaskReceiveReq taskReceiveReq) {
        AgvTaskReceiveDto agvTaskReceiveDto = TaskConverter.INSTANCE.agvTaskReceiveReqToDto(taskReceiveReq);
        return RestResponse.ok(taskService.receiveAgvTask(agvTaskReceiveDto));
    }

    @PostMapping(value = "aloneMoveTaskReceive")
    @ApiOperation(value = "单车移动任务下发")
    public RestResponse aloneMoveTaskReceive(@RequestBody AloneMoveTaskReceiveDto taskReceiveDto) {
        TaskDO task = taskService.createAloneMove(taskReceiveDto);
        log.info("单车移动任务：{}", task);
        return RestResponse.ok(task);
    }

    @PostMapping(value = "amrTransitTaskReceive")
    @ApiOperation(value = "AMR搬运任务下发")
    public RestResponse amrTaskReceive(@RequestBody @Validated AmrTaskReceiveReq taskReceiveReq) {
        AmrTaskReceiveDto amrTaskReceiveDto = TaskConverter.INSTANCE.amrTaskReceiveReqToDto(taskReceiveReq);
        taskService.receiveAmrTransitTask(amrTaskReceiveDto);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "amrSinglePointMove/{pointName}")
    @ApiOperation(value = "AMR单点移动下发")
    public RestResponse amrSinglePointMove(@PathVariable("pointName") String pointName) {
        taskService.amrSinglePointMove(pointName);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "taskQuery")
    @ApiOperation(value = "任务查询")
    public RestResponse<PageResult<TaskQueryResp>> queryTask(@RequestBody TaskQueryReq taskQueryReq) {
        TaskQueryDto taskQueryDto = TaskConverter.INSTANCE.taskQueryReqToDto(taskQueryReq);
        PageResult<TaskQueryResult> queryResult = taskService.taskQuery(taskQueryDto);
        List<TaskQueryResp> taskQueryResps =
                TaskConverter.INSTANCE.taskQueryResultListToRespList(queryResult.getData());
        return RestResponse.ok(new PageResult<>(queryResult.getTotal(), taskQueryResps));
    }

    @PostMapping(value = "distinctTaskStatusNum")
    @ApiOperation(value = "不同任务类型数量查询")
    public RestResponse<TaskStatusNumResp> queryTaskStatusNum(@RequestBody TaskQueryReq taskQueryReq) {
        TaskQueryDto taskQueryDto = TaskConverter.INSTANCE.taskQueryReqToDto(taskQueryReq);
        TaskStatusNumDto taskStatusNumDto = taskService.taskStatusNumQuery(taskQueryDto);
        TaskStatusNumResp taskStatusNumResp = TaskConverter.INSTANCE.taskStatusNumDtoToResp(taskStatusNumDto);
        return RestResponse.ok(taskStatusNumResp);
    }

    @PostMapping(value = "modifyPriority")
    @ApiOperation(value = "修改任务优先级")
    public RestResponse modifyTaskPriority(@RequestBody ModifyTaskPriorityReq modifyTaskPriorityReq) {
        ModifyTaskPriorityDto modifyTaskPriorityDto = TaskConverter.INSTANCE.modifyTaskPriorityReqToDto(modifyTaskPriorityReq);
        taskService.modifyPriority(modifyTaskPriorityDto);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "stopTask")
    @ApiOperation(value = "暂停任务")
    public RestResponse stopAllTask(@RequestBody PauseTaskDto pauseTaskDto) {
        taskService.pauseTask(pauseTaskDto);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "recoveryTask")
    @ApiOperation(value = "恢复任务")
    public RestResponse recoveryAllTask(@RequestBody RecoveryTaskDto recoveryTaskDto) {
        taskService.recoveryTask(recoveryTaskDto);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "cancelTask")
    @ApiOperation(value = "取消任务")
    public RestResponse cancelTask(@RequestBody CancelTaskDto cancelTaskDto) {
        taskService.cancelTask(cancelTaskDto);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "notifySubTaskComplete")
    @ApiOperation(value = "通知车辆当前子任务完成")
    public RestResponse notifySubTaskComplete(String vehicleId) {
        taskService.notifySubTaskComplete(vehicleId);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "executeTask")
    @ApiOperation(value = "车辆执行下一个子任务")
    public RestResponse executeTask(String vehicleId) {
        taskService.executeTask(vehicleId);
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "getTaskOperationStatus")
    @ApiOperation(value = "获取任务操作状态【0-处理中；1-暂停处理】")
    public RestResponse<String> getTaskOperationStatus(@RequestParam("deviceType") String deviceType) {
        return RestResponse.ok(taskService.getTaskOperationStatus(deviceType));
    }

    @PostMapping(value = "changeTaskOperationStatus")
    @ApiOperation(value = "修改任务操作状态")
    public RestResponse changeTaskOperationStatus(@RequestBody @Validated TaskOperationStatusChangeReq taskOperationStatusChangeReq) {
        taskService.changeTaskOperationStatus(taskOperationStatusChangeReq.getDeviceType(), taskOperationStatusChangeReq.getStatus());
        return RestResponse.OK_VOID;
    }

    @PostMapping(value = "queryExecutionTask")
    @ApiOperation(value = "查询当前地图是否有任务")
    public RestResponse queryExecutionTask(@RequestBody @Validated QueryExecutionTaskReq queryExecutionTaskReq) {
        return RestResponse.ok(taskService.queryExecutionTask(queryExecutionTaskReq));
    }
}
