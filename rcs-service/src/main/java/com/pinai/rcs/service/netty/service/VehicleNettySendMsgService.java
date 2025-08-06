package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;

import java.util.List;

public interface VehicleNettySendMsgService<T> {

    /**
     * 分析任务、保存该任务
     *
     * @param vehicleId         车辆标识
     * @param operationFeedback 操作反馈
     * @param subTaskPO         子任务
     * @return boolean
     */
    boolean analysisTask(String vehicleId, VehicleOperationFeedback operationFeedback, VehicleSubTaskPO subTaskPO);


    /**
     * 推送消息到车辆消息队列
     *
     * @param vehicleMsgBean 车辆味精豆
     * @param vehicleId      车辆标识
     * @return boolean
     */
    boolean pushMsgToVehicleQueue(VehicleMsgBean vehicleMsgBean, String vehicleId);
    /**
     * 发送指令
     *
     * @param message
     * @param vehicleId
     * @return
     */
    boolean msgSend(T message, String vehicleId);
}
