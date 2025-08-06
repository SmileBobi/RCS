package com.pinai.rcs.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultType {
    OK("成功"),
    FAIL("失败");

    private String desc;
}
