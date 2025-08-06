package com.pinai.rcs.common.exception;

import com.pinai.rcs.common.constant.CommonResponseCode;

public class LockFailException extends RcsException {
    public LockFailException() {
        super(CommonResponseCode.LOCK_FAILURE);
    }
}
