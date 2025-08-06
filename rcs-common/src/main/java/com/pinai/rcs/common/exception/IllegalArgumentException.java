package com.pinai.rcs.common.exception;

import com.pinai.rcs.common.constant.CommonResponseCode;

/**
 * 非法参数
 */
public class IllegalArgumentException extends RcsException {

    public IllegalArgumentException(String errorMessage) {
        super(CommonResponseCode.ILLEGAL_ARGUMENT, errorMessage);
    }

}
