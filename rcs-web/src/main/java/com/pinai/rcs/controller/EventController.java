package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.common.event.EventProducer;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.event.eneity.TaskAssignEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping(value = "/event")
@RestController
public class EventController {

    @Autowired
    private EventProducer eventProducer;

    @PostMapping(value = "taskAssign")
    public RestResponse taskAssignEvent() {
        TaskAssignEntity taskAssignEntity = new TaskAssignEntity("11111", "2222");
        eventProducer.post(IdentifierConstant.TASK_ASSIGN, taskAssignEntity);
        return RestResponse.OK_VOID;
    }

}
