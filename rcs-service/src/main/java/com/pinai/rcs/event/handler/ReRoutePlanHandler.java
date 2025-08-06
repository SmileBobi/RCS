package com.pinai.rcs.event.handler;

import com.pinai.rcs.common.event.EventConsume;
import com.pinai.rcs.common.event.EventHandler;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.service.ReRoutePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * eventBus路径规划监听
 */
@EventConsume(identifier = IdentifierConstant.REROUTE_PLAN)
@Component
public class ReRoutePlanHandler implements EventHandler<String> {

    @Autowired
    private ReRoutePlanService reRoutePlanService;

    @Override
    public boolean process(String vehicleId) {
        return reRoutePlanService.reroutePlan(vehicleId);
    }
}
