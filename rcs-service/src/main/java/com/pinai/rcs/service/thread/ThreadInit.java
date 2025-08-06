package com.pinai.rcs.service.thread;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.pinai.rcs.common.exception.LogUncaughtExceptionHandler;
import com.pinai.rcs.netty.server.NettyServerRunnable;
import com.pinai.rcs.service.algo.TrafficControl;
import com.pinai.rcs.service.netty.service.runnable.VehicleInitRunnable;
import com.pinai.rcs.service.runnable.TrafficControlRunnable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
public class ThreadInit {

    private final ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(4, 16,
            1, TimeUnit.HOURS,
            new LinkedBlockingQueue<>(1000),
            ThreadFactoryBuilder.create()
                    .setUncaughtExceptionHandler(new LogUncaughtExceptionHandler())
                    .setNamePrefix("system-thread-")
                    .build());

    @Autowired
    private TrafficControl trafficControl;
    @Autowired
    private NettyServerRunnable nettyServerRunnable;
    @Autowired
    private VehicleInitRunnable vehicleInitRunnable;

    @PostConstruct
    public void threadInit() {
        // 交通管制
        threadStart(new TrafficControlRunnable(trafficControl));
        //车辆通讯
        threadStart(nettyServerRunnable);
        //清除车辆实时信息、任务恢复等处理
        threadStart(vehicleInitRunnable);
    }

    public void threadStart(Runnable runnable) {
        // 先实现
        threadPoolExecutor.execute(runnable);
    }


}
