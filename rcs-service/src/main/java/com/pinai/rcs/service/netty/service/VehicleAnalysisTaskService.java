package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;

/**
 * 车辆分析任务服务
 *
 * @author pinai
 * @date 2021/09/13
 */
public interface VehicleAnalysisTaskService<T> {
    /**
     * 分析任务、保存该任务
     *
     * @param vehicleId     车辆标识
     * @param operationCode 操作码
     * @return boolean
     */
    boolean analysisTask(String vehicleId, String operationCode);
}
