package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;

/**
 * 车辆amr操作服务
 *
 * @author pinai
 * @date 2021/09/13
 */
public interface VehicleAmrAnalysisTaskService {

    /**
     * 分析任务
     *
     * @param operationCode 操作码
     * @param dto           dto
     * @return boolean
     */
    boolean analysisTask(String operationCode, AmrInstructionIssuedDto dto);
}
