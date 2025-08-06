package com.pinai.rcs.job.component;

import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.event.eneity.TaskMatchEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TaskMatchTask {

    @Autowired
    private EventProducer eventProducer;

//    @Scheduled(cron = "0 0/5 * * * ?")
    @Scheduled(cron = "0 0/1 * * * ?")
    public void taskMatchCompensateTask() {
        TaskMatchEntity taskMatchEntity = new TaskMatchEntity();
        eventProducer.post(IdentifierConstant.TASK_MATCH, taskMatchEntity);
    }

}
