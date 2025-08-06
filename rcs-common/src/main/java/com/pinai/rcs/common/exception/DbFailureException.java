package com.pinai.rcs.common.exception;

import com.pinai.rcs.common.constant.CommonResponseCode;

public class DbFailureException extends RcsException {

    public DbFailureException() {
        super(CommonResponseCode.DB_FAILURE);
    }

}
