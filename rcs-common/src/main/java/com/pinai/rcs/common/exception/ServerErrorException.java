package com.pinai.rcs.common.exception;

import com.pinai.rcs.common.constant.CommonResponseCode;

/**
 * 服务器错误
 */
public class ServerErrorException extends RcsException {

    public ServerErrorException() {
        super(CommonResponseCode.SERVER_ERROR);
    }

}
