package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务运输类型
 */
@Getter
@AllArgsConstructor
public enum TaskTransferTypeEnum {

    DEFAULT("0", "非搬运任务"),
    AGV_CAN_LEAVE("1", "搬运完成放下货架，AGV可离开"),
    AGV_CANNOT_LEAVE("2", "搬运完成需等待，最后把货架搬到其他处"),
    AMR_NOTIFY_LEAVE("3", "AMR搬运完成后，等待通知离开");

    private String transferType;
    private String descr;

}
