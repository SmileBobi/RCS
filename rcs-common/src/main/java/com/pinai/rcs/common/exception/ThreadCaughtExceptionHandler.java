package com.pinai.rcs.common.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ThreadCaughtExceptionHandler implements Thread.UncaughtExceptionHandler {
    @Override
    public void uncaughtException(Thread t, Throwable e) {
        log.error(String.format("线程[ %s ]执行异常", t.getName()), e);
    }
}
