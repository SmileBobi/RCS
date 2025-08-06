package com.pinai.rcs.common.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.CommonResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler({Exception.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public RestResponse handleGlobalException(Exception e) {
        log.error("全局异常信息", e);
        return RestResponse.FAIL_SERVER_ERROR;
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RestResponse handleArgumentNotValidException(MethodArgumentNotValidException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String errorMessage = fieldErrors.get(0).getDefaultMessage();
        log.warn("参数校验异常，ex = {}", errorMessage);
        return RestResponse.fail(CommonResponseCode.ILLEGAL_ARGUMENT, errorMessage);
    }

    @ExceptionHandler({NotLoginException.class})
    @ResponseStatus(HttpStatus.OK)
    public RestResponse handlerNotLoginException(NotLoginException e) {
        log.warn("saToken异常，ex = {}", e);
        e.printStackTrace();
        String message = "";
        switch (e.getType()) {
            case NotLoginException.NOT_TOKEN:
                message = NotLoginException.NOT_TOKEN_MESSAGE;
                break;
            case NotLoginException.INVALID_TOKEN:
                message = NotLoginException.INVALID_TOKEN_MESSAGE;
                break;
            case NotLoginException.TOKEN_TIMEOUT:
                message = NotLoginException.TOKEN_TIMEOUT_MESSAGE;
                break;
            case NotLoginException.BE_REPLACED:
                message = NotLoginException.BE_REPLACED_MESSAGE;
                break;
            case NotLoginException.KICK_OUT:
                message = NotLoginException.KICK_OUT_MESSAGE;
                break;
            default:
                message = NotLoginException.DEFAULT_MESSAGE;
                break;
        }
        return RestResponse.fail(CommonResponseCode.TOKEN_ERROR, message);
    }

    /**
     * 异常处理程序没有角色
     *
     * @param exception 异常
     * @return {@link RestResponse}
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(NotRoleException.class)
    public RestResponse handlerNotRoleException(NotRoleException exception) {
        log.warn("handlerNotRoleException [{}]", exception.toString());
        return RestResponse.fail(CommonResponseCode.USER_NO_ROLE_LOCKED_ERROR, exception.getMessage());
    }

    /**
     * 没有权限
     *
     * @param exception
     * @return
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(NotPermissionException.class)
    public RestResponse handlerNotPermissionException(NotPermissionException exception) {
        log.warn("handlerNotPermissionException [{}]", exception.toString());
        return RestResponse.fail(CommonResponseCode.USER_NO_PERMISSION_LOCKED_ERROR, exception.getMessage());
    }

}
