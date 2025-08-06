package com.pinai.rcs.service.abstractoperation;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.pinai.rcs.common.exception.BusinessException;
import com.pinai.rcs.constant.*;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import com.pinai.rcs.service.VehicleDispatchService;
import com.pinai.rcs.service.netty.service.VehicleMsgCacheService;
import com.pinai.rcs.service.netty.service.VehicleNettySendMsgService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 抽象车辆分析任务
 *
 * @author pinai
 * @date 2021/11/16
 */
public abstract class AbstractVehicleAnalysisTask<T> {

    @Autowired
    protected VehicleNettySendMsgService msgService;

    @Autowired
    protected VehicleMsgCacheService msgCacheService;

    @Autowired
    protected VehicleDispatchService dispatchService;

    /**
     * 分析任务
     *
     * @param t t
     * @return boolean
     */
    public abstract boolean analysisTask(T t);


    /**
     * 车辆任务检查
     *
     * @param vehicleDispatchDto 车辆调度信息
     * @param vehicleSubTaskPO   车辆任务
     */
    public abstract void vehicleTaskCheck(VehicleDispatchDto vehicleDispatchDto, VehicleSubTaskPO vehicleSubTaskPO);

    /**
     * 任务处理
     *
     * @param task 任务
     */
    public abstract void taskProcessing(VehicleSubTaskPO task);


    public void uniteCheck(VehicleSubTaskPO vehicleSubTask) {
        String vehicleId = vehicleSubTask.getVehicleId();
        if (StrUtil.isEmpty(vehicleId)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_ID_IS_NULL);
        }
        VehicleDispatchDto vehicleInfo = dispatchService.getVehicleInfo(vehicleId);
        if (ObjectUtil.isNull(vehicleInfo)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_INFO_NOT_EXIST, vehicleId);
        }
        if (vehicleInfo.getEnableState().equals(VehicleEnableStateType.STOP)) {
            throw new BusinessException(VehicleResponseCode.VEHICLE_IS_NOT_START, vehicleId);
        }
        vehicleTaskCheck(vehicleInfo, vehicleSubTask);
    }

    public VehicleMsgBean initSendMessage(String instruction) {
        return VehicleMsgBean.builder()
                .id(IdUtil.simpleUUID())
                .msgType(VehicleMessageType.DATA)
                .path(VehicleMessagePath.DRIVEUNIT_COMMAND)
                .content(instruction)
                .build();
    }

}
