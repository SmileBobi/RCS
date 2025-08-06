package com.pinai.rcs.service;


import com.pinai.rcs.constant.VehicleOperationEnum;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;

/**
 * 车辆调度服务
 *
 * @author pinai
 * @date 2021/07/22
 */
public interface VehicleDispatchService {

    /**
     * 发送任务
     *
     * @param operationFeedback 操作反馈
     * @return boolean
     */
    boolean sendTask(VehicleOperationFeedback operationFeedback);

    /**
     * amr创建指令
     *
     * @param vehicleId            车辆标识
     * @param vehicleOperationEnum 指令码
     * @return boolean
     */
    boolean createInstruction(String vehicleId, VehicleOperationEnum vehicleOperationEnum);

    /**
     * 获取车辆信息
     *
     * @param vehicleId 车辆标识
     * @return {@link VehicleDispatchDto}
     */
    VehicleDispatchDto getVehicleInfo(String vehicleId);

}
