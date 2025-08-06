package com.pinai.rcs.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaskOperationStatusEnum {

    EXECUTING("0"),
    SUSPEND("1"),
    STOP("2");

    private String status;

}
