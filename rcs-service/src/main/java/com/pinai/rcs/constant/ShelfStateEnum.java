package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ShelfStateEnum {

    IDLE("01", "空闲"),
    EXECUTING("00", "执行任务中");

    private final String state;
    private final String descr;

}
