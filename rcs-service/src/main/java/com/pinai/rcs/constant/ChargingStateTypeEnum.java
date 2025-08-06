package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 充电状态枚举类型
 *
 * @author pinai
 * @date 2021/11/08
 */
@AllArgsConstructor
@Getter
public enum ChargingStateTypeEnum {
    WORKING("00", "工作中"),
    IDLE("01", "空闲"),
    ERROR("02", "异常"),
    AWAIT("03", "待充电(已安排充电对接的小车,正在路上)"),
    SHUTDOWN("04", "关机、禁用状态下"),
    NORMAL("05", "正常"),
    SCRAP("06", "报废");

    /**
     * 状态类型
     */
    private String stateType;

    /**
     * 解释
     */
    private String stateDesc;
}
