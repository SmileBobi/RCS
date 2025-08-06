package com.pinai.rcs.common.aop;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.constant.ResultType;
import com.pinai.rcs.common.entity.ServerInterfaceLog;
import com.pinai.rcs.common.exception.ExceptionConverter;
import com.pinai.rcs.common.exception.RcsException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@Aspect
@Slf4j
@Order(0)
public class RcsApiAop {

    @Pointcut("execution(public * com.pinai.rcs.controller..*.*(..))" +
            "&& !execution(public * com.pinai.rcs.controller..*.getPathDtos(..))")
    public void apiPointCut() {
    }

    @Around(value = "apiPointCut()")
    public Object doApi(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        Date startTime = new Date();
        Object request = ArrayUtil.isNotEmpty(args) ? args[0] : null;

        try {

            // 校验参数
            if (request instanceof AbstractRestRequest) {
                ((AbstractRestRequest) request).checkInput();
            }

            Object response = joinPoint.proceed();

            // successLog(startTime, response, request);

            return response;
        } catch (Throwable throwable) {
            log.error("服务器位置异常，请确认整改", throwable);

            // 异常转换
            RcsException rcsException = ExceptionConverter.toRcsException(throwable);

            // 记录失败日志
            failLog(startTime, rcsException, request);

            return RestResponse.fail(rcsException.getErrorCode(), rcsException.getErrorMessage());
        }
    }

    private void successLog(Date startTime, Object response, Object request) {
        log(startTime, null, request, response);
    }

    private void failLog(Date startTime, RcsException rcsException, Object request) {
        log(startTime, rcsException, request, null);
    }

    private void log(Date startTime, RcsException e, Object request, Object response) {
        Date endTime = new Date();
        ServerInterfaceLog serverInterfaceLog = null;
        try {
            serverInterfaceLog = new ServerInterfaceLog();
            serverInterfaceLog.setStartTime(startTime);
            serverInterfaceLog.setEndTime(endTime);
            serverInterfaceLog.setCostMillis(endTime.getTime() - startTime.getTime());
            serverInterfaceLog.setRequest(JSONUtil.toJsonStr(request));
            if (e != null) {
                serverInterfaceLog.setResult(ResultType.FAIL);
                serverInterfaceLog.setErrorMessage(e.getMessage());
            } else {
                serverInterfaceLog.setResult(ResultType.OK);
                serverInterfaceLog.setResponse(JSONUtil.toJsonStr(response));
            }

            log.info(JSONUtil.toJsonStr(serverInterfaceLog));
        } catch (Exception exception) {
            log.error("AOP rcs api log fail, serverInterfaceLog = {}", serverInterfaceLog);
            log.error("AOP rcs api log fail, error : ", exception);
        }
    }

}
