package com.pinai.rcs.service.abstractoperation;

import com.pinai.rcs.netty.reply.VehicleSubTaskPO;

/**
 * 摘要车辆操作
 *
 * @author pinai
 * @date 2021/11/23
 */
public abstract class AbstractVehicleOperation {

    /**
     * 分析任务：接受任务、保存任务、转化成对应的指令码
     *
     * @param task 任务
     * @return boolean
     */
    public abstract boolean analyzeTask(VehicleSubTaskPO task);
}
