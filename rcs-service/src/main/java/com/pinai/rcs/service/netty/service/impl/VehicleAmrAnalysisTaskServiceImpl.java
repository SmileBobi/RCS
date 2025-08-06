package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.common.VehicleMsgFactory;
import com.pinai.rcs.constant.VehicleOperationCode;
import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.constant.VehicleOperationResult;
import com.pinai.rcs.constant.VehicleStateInfo;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import com.pinai.rcs.repository.TaskRepository;
import com.pinai.rcs.service.TaskService;
import com.pinai.rcs.service.netty.service.VehicleAmrAnalysisTaskService;
import com.pinai.rcs.service.netty.service.VehicleMsgCacheService;
import com.pinai.rcs.service.netty.service.VehicleNettySendMsgService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 车辆amr 分析任务服务
 *
 * @author pinai
 * @date 2021/10/26
 */
@Service
@Slf4j
public class VehicleAmrAnalysisTaskServiceImpl implements VehicleAmrAnalysisTaskService {

    @Autowired
    private VehicleNettySendMsgService msgService;

    @Autowired
    private VehicleMsgCacheService vehicleMsgCacheService;

    @Autowired
    private TaskRepository taskRepository;

    @Override
    public boolean analysisTask(String operationCode, AmrInstructionIssuedDto amrInstructionIssuedDto) {
        String amrId = amrInstructionIssuedDto.getAmrId();
        String time = vehicleMsgCacheService.getVehiclePauseMsg(amrId);

        if (StrUtil.isNotBlank(time) && !VehicleOperationCode.STOP_CHARGE.equals(operationCode) && !VehicleOperationCode.RECOVER.equals(operationCode)) {
            //暂停中只支持停止充电命令、恢复命令
            log.error("车辆 [ {} ] 是 [暂停] 状态,当前执行的指令[ {} ], 暂停只支持停止充电命令、恢复命令.", amrId, operationCode);
            return false;
        }

        VehicleCurrent vehicleCurrent = vehicleMsgCacheService.getVehicleCurrent(amrId);

        if (ObjectUtil.isEmpty(vehicleCurrent)) {
            log.error("车辆 [ {} ] 车辆实时信息为空", amrId);
            return false;
        }

        VehicleSubTaskPO vehicleSubTaskPO = VehicleMsgFactory.initVehicleAmrSubTask(operationCode);

        //获取当前车辆是否任务
        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(amrId);

        switch (operationCode) {
            case VehicleOperationCode.MOVE:
                //点位、方向、商品信息
                if (vehicleCurrent.getX().equals(amrInstructionIssuedDto.getX()) && vehicleCurrent.getY().equals(amrInstructionIssuedDto.getY())) {
                    //当前发送的点和车辆当时点相同、直接返回 true
                    log.error("车辆 [ {} ] 当前坐标[ {},{} ] 和发送的坐标 [  {},{} ] 相同", amrId, vehicleCurrent.getX(), vehicleCurrent.getY(), amrInstructionIssuedDto.getX(), amrInstructionIssuedDto.getY());
                    return true;
                }
                vehicleSubTaskPO.setAmrPointName(amrInstructionIssuedDto.getPointName());
                vehicleSubTaskPO.setX(amrInstructionIssuedDto.getX());
                vehicleSubTaskPO.setY(amrInstructionIssuedDto.getY());
                vehicleSubTaskPO.setTheta(amrInstructionIssuedDto.getTheta());
                if (CollUtil.isNotEmpty(amrInstructionIssuedDto.getAmrCommodityDtoList())) {
                    vehicleSubTaskPO.setAmrCommodityDtoList(amrInstructionIssuedDto.getAmrCommodityDtoList());
                }
                break;
            case VehicleOperationCode.CHARGE:
                //发送充电点的位置、方向、
                vehicleSubTaskPO.setX(amrInstructionIssuedDto.getX());
                vehicleSubTaskPO.setY(amrInstructionIssuedDto.getY());
                vehicleSubTaskPO.setTheta(amrInstructionIssuedDto.getTheta());
                break;
            case VehicleOperationCode.STOP_CHARGE:
                //当前车辆是充电状态、否则不能停止充电、发送停止充电时、要发送休息点的坐标和方向、不能只发送指令、
                if (!vehicleCurrent.getState().equals(VehicleStateInfo.CHARGING)) {
                    log.error("车辆 [ {} ] 实时状态为[ {} ]、不需要停止充电", amrId, vehicleCurrent.getState());
                    return false;
                }
                vehicleSubTaskPO.setX(amrInstructionIssuedDto.getX());
                vehicleSubTaskPO.setY(amrInstructionIssuedDto.getY());
                vehicleSubTaskPO.setTheta(amrInstructionIssuedDto.getTheta());
                break;
            case VehicleOperationCode.PAUSE:
                //只有移动任务时、才能发送暂停指令、如果移动任务是点位置执行完成、搬运任务完成时删除任务、不能进行暂停。
                if (ObjectUtil.isEmpty(vehicleTask)) {
                    log.error("车辆 [ {} ] 任务为空、不能暂停", amrId);
                    return false;
                }
                String taskState = vehicleTask.getTaskState();
                if (!vehicleTask.getGeneralType().equals(VehicleOperationCode.MOVE) || taskState.equals(VehicleOperationResult.COMPLETED)) {
                    log.error("车辆 [ {} ] 任务不是移动任务或任务已经完成", amrId);
                    return false;
                }
                vehicleSubTaskPO = vehicleTask;
                vehicleMsgCacheService.setVehiclePauseMsg(amrId, DateUtil.now());
                break;
            case VehicleOperationCode.RECOVER:
                //恢复移动任务、需要查询是否存在任务、如果没有任务、没有办法恢复
                if (ObjectUtil.isEmpty(vehicleTask)) {
                    log.error("车辆 [ {} ] 任务为空、不能恢复", amrId);
                    return false;
                }
                vehicleSubTaskPO = vehicleTask;
                break;
            case VehicleOperationCode.AMR_INITIAL_POSE:
                //发送指令即可
                break;
            default:
                log.error("暂未处理指令");
                break;
        }
        //if (StrUtil.isNotBlank(time) && VehicleOperationCode.RECOVER.equals(operationCode)) {
        //    vehicleMsgCacheService.delVehiclePauseMsg(amrId);
        //}
        List<TaskDO> taskDo = taskRepository.getTaskListByVehicleId(amrId);
        if (CollUtil.isNotEmpty(taskDo)) {
            taskDo.stream().findFirst().ifPresent(data -> amrInstructionIssuedDto.setBeginTime(DateUtil.formatDateTime(data.getStartTime())));
        }
        amrInstructionIssuedDto.setOperationCode(vehicleSubTaskPO.getGeneralType());
        amrInstructionIssuedDto.setOperationId(vehicleSubTaskPO.getOperationId());
        if (!VehicleOperationEnum.AMR_INITIAL_POSE.getCode().equals(amrInstructionIssuedDto.getOperationCode())) {
            vehicleMsgCacheService.saveVehicleTask(vehicleSubTaskPO, amrId);
        }
        boolean insertQueueResult = msgService.pushMsgToVehicleQueue(VehicleMsgFactory.initAmrSendMessage(amrInstructionIssuedDto), amrId);
        if (insertQueueResult) {
            log.info("指令添加队列：[{}]", JSONObject.toJSONString(amrInstructionIssuedDto));
            return true;
        }
        // VehicleSubTaskPO subTaskPO = VehicleSubTaskPOConverter.INSTANCE.VehicleSubTaskPO(amrInstructionIssuedDto);
        return Boolean.FALSE;
    }
}
