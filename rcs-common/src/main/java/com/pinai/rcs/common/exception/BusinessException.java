package com.pinai.rcs.common.exception;

import com.pinai.rcs.common.constant.ResponseCode;

/**
 * 业务异常
 */
public class BusinessException extends RcsException {

    public BusinessException(ResponseCode responseCode, Object... codeMessageArgs) {
        super(responseCode, codeMessageArgs);
    }

}
