package com.pinai.rcs.service.netty.service.impl;

import com.pinai.rcs.constant.VehicleOperationCode;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import com.pinai.rcs.service.netty.service.VehicleAnalysisTaskService;
import org.apache.poi.ss.formula.functions.T;

public class VehicleAnalysisTaskServiceImpl implements VehicleAnalysisTaskService<T> {
    @Override
    public boolean analysisTask(String vehicleId, String operationCode) {
        switch (operationCode) {
            case VehicleOperationCode.ROUTE:
                break;
            case VehicleOperationCode.MOVE:
                break;
            default:
                break;
        }
        return false;
    }
}
