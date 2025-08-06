package com.pinai.rcs.common.exception;

import com.pinai.rcs.common.constant.ResponseCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 异常基类
 */
@Setter
@Getter
public class RcsException extends RuntimeException {

    private String errorCode;

    private String errorMessage;

    public RcsException(ResponseCode responseCode, Object... codeMessageArgs) {
        super(String.format(responseCode.getMessage(), codeMessageArgs));
        this.errorCode = responseCode.getCode();
        if (codeMessageArgs != null && codeMessageArgs.length > 0) {
            this.errorMessage = String.format(responseCode.getMessage(), codeMessageArgs);
        } else {
            this.errorMessage = responseCode.getMessage();
        }
    }

}
