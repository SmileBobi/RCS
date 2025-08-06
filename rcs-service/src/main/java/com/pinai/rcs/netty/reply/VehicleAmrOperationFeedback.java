package com.pinai.rcs.netty.reply;

import lombok.Data;

import java.util.List;

/**
 * AGV指令反馈
 */
@Data
public class VehicleAmrOperationFeedback {
    /**
     * AGV 本机 ID
     */
    private String amrId;

    /**
     * 动作指令
     */
    private String operationCode;

    /**
     * 动作指令 ID
     */
    private String operationId;

    /**
     * 朝向(AGV 或者货架旋转后的朝向)
     */
    private int direction;

    /**
     * 执行结果
     */
    private String result;

    /**
     * 指令状态
     */
    private String instructionState;

    /**
     * 错误信息
     */
    private String errorMsg;
}
