package com.pinai.rcs.service.impl;

import cn.hutool.json.JSONUtil;
import com.pinai.rcs.annotation.DeviceTypeAnnotation;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.converter.SubtaskDtoConverter;
import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.db.SubTaskDO;
import com.pinai.rcs.entity.db.SubtaskGoodsInfo;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.repository.AmrPointRepository;
import com.pinai.rcs.repository.SubtaskRepository;
import com.pinai.rcs.service.DeviceTaskStrategy;
import com.pinai.rcs.service.SubTaskService;
import com.pinai.rcs.service.netty.service.VehicleAmrInstructionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * AMR 任务策略
 */
@Slf4j
@Component
@DeviceTypeAnnotation(DeviceTypeEnum.AMR)
public class AmrTaskStrategy implements DeviceTaskStrategy {

    @Autowired
    private SubtaskRepository subtaskRepository;
    @Autowired
    private VehicleAmrInstructionService vehicleAmrInstructionService;
    @Autowired
    private AmrPointRepository amrPointRepository;
    @Autowired
    private SubTaskService subTaskService;

    @Override
    public List<SubTaskDO> splitTransitTask(VehicleAlgDto vehicleAlgDto, TaskDO task) {
        // amr下发任务时已经保存子任务
        List<SubTaskDO> subTaskList = subtaskRepository.querySubTasksByTaskId(task.getTaskId());
        return subTaskList;
    }

    @Override
    public void moveTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO) {
        log.info("AMR车辆 {} 执行任务 {}", vehicleAlgDto.getVehicleId(), subTaskDO);
        // 获取点信息
        AmrPoint point = amrPointRepository.getPointById(subTaskDO.getDestination());
        String goodsInfo = subTaskDO.getGoodsInfo();
        List<SubtaskGoodsInfo> goodsInfos = JSONUtil.toList(goodsInfo, SubtaskGoodsInfo.class);
        vehicleAmrInstructionService.taskMove(vehicleAlgDto.getVehicleId(), point.getYawAngle(), point.getX(), point.getY(),
                point.getName(), SubtaskDtoConverter.INSTANCE.subTaskGoodsInfoListToAmrCommodityDto(goodsInfos));
    }

    @Override
    public void chargeTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO) {
        AmrPoint point = amrPointRepository.getPointById(subTaskDO.getDestination());
        vehicleAmrInstructionService.charge(vehicleAlgDto.getVehicleId(), point.getYawAngle(), point.getX(), point.getY());
    }

    @Override
    public List<SubTaskDO> chargeTaskSplit(VehicleAlgDto vehicleAlgDto, TaskDO taskDO) {
        // amr充电和移动任务合并
        List<SubTaskDO> subTaskList = new ArrayList<>();
        int seq = 1;
        SubTaskDO subTask = subTaskService.initChargeSubTask(taskDO.getTaskId(), vehicleAlgDto.getVehicleId(), taskDO.getDestination());
        subTask.setSeq(seq++);
        subTaskList.add(subTask);
        return subTaskList;
    }

    @Override
    public void stopChargeTaskExecute(VehicleAlgDto vehicleAlgDto, SubTaskDO subTaskDO) {
        AmrPoint point = amrPointRepository.getPointById(subTaskDO.getDestination());
        vehicleAmrInstructionService.stopCharge(vehicleAlgDto.getVehicleId(), point.getYawAngle(), point.getX(), point.getY());
    }

    @Override
    public List<SubTaskDO> stopChargeTaskSplit(VehicleAlgDto vehicleAlgDto, TaskDO taskDO) {
        List<SubTaskDO> subTaskList = new ArrayList<>();
        int seq = 1;
        SubTaskDO subTask = subTaskService.initStopChargeSubTask(taskDO.getTaskId(), vehicleAlgDto.getVehicleId(), taskDO.getDestination());
        subTask.setSeq(seq++);
        subTaskList.add(subTask);
        return subTaskList;
    }
}
