package com.pinai.rcs.common.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

public class ExceptionConverter {

    public static RcsException toRcsException(Throwable e) {
        if (e instanceof RcsException) {
            return (RcsException) e;
        }
        if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException exception = (MethodArgumentNotValidException) e;
            List<FieldError> fieldErrors = exception.getBindingResult().getFieldErrors();
            return new IllegalArgumentException(fieldErrors.get(0).getDefaultMessage());
        }
        if (e instanceof DataAccessException) {
            return new DbFailureException();
        }
        return new ServerErrorException();
    }

}
