package com.pinai.rcs.service.abstractoperation;

import com.pinai.rcs.constant.AgvVehicleOperationEnum;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;

/**
 * 抽象车辆指令
 *
 * @author pinai
 * @date 2021/11/23
 */
public abstract class AbstractTaskInstruction<T> {

    /**
     * 初始化指令
     *
     * @param operationCode 操作码
     * @param vehicleId     vehciel id
     * @return {@link T}
     */
    public abstract T initInstruction(String vehicleId, String operationCode);
}
