package com.pinai.rcs.service.runnable;

import cn.hutool.core.thread.ThreadUtil;
import com.pinai.rcs.service.algo.TrafficControl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
public class TrafficControlRunnable implements Runnable {

    private static final int EXEC_TIME_INTERVAL = 200;

    private final TrafficControl trafficControl;

    public TrafficControlRunnable(TrafficControl trafficControl) {
        this.trafficControl = trafficControl;
    }

    @Override
    public void run() {
        while (true) {
            long startTime = System.currentTimeMillis();
            try {
                trafficControl.trafficControl();
            } catch (Exception e) {
                log.error("交通管制发生异常", e);
            }
            long endTime = System.currentTimeMillis();
            long elapsedTime = endTime - startTime;
            if (elapsedTime < EXEC_TIME_INTERVAL) {
                ThreadUtil.sleep(EXEC_TIME_INTERVAL - elapsedTime);
            }
        }
    }
}
