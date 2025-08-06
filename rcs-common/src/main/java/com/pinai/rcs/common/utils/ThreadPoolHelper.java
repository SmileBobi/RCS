package com.pinai.rcs.common.utils;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.pinai.rcs.common.exception.ThreadCaughtExceptionHandler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolHelper {

    private static final int THREAD_POOL_CORE_SIZE = 0;

    private static final int THREAD_POOL_MAXIMUM_SIZE = 1;

    private static final int KEEP_ALIVE_TIME = 10;

    private static final TimeUnit DEFAULT_TIME_UNIT = TimeUnit.MINUTES;

    private ThreadPoolHelper() {
    }

    public static ThreadPoolExecutor buildDefualtThreadPool(String threadNamePrefix) {
        return new ThreadPoolExecutor(THREAD_POOL_CORE_SIZE,
                THREAD_POOL_MAXIMUM_SIZE,
                KEEP_ALIVE_TIME,
                DEFAULT_TIME_UNIT,
                new LinkedBlockingQueue<>(Integer.MAX_VALUE),
                ThreadFactoryBuilder.create()
                        .setNamePrefix(threadNamePrefix)
                        .setUncaughtExceptionHandler(new ThreadCaughtExceptionHandler())
                        .build()
        );
    }

}
