package com.pinai.rcs.job.component;

import cn.hutool.core.util.ObjectUtil;
import com.pinai.rcs.entity.db.ChargerStrategy;
import com.pinai.rcs.factory.VehicleChargeStrategyFactory;
import com.pinai.rcs.service.*;
import com.pinai.rcs.service.impl.AgvChargingService;
import com.pinai.rcs.service.impl.AmrChargingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 充电策略任务
 *
 * @author pinai
 * @date 2021/10/11
 */
@Slf4j
@Component
public class ChargerStrategyTask {

    @Autowired
    private ChargerStrategyService strategyService;

    @Autowired
    private VehicleChargeStrategyFactory vehicleChargeStrategyFactory;

    @Autowired
    private ChargerQueueService chargerQueueService;

    @Autowired
    private AgvChargingService agvChargingService;

    @Autowired
    private AmrChargingService amrChargingService;

    /**
     * 20秒执行一次充电策略处理
     */
    @Scheduled(cron = "0/60 * * * * ? ")
    private void chargerStrategyDispose() {
        ChargerStrategy strategy = strategyService.getChargerStrategy();
        if (ObjectUtil.isEmpty(strategy)) {
            log.error("充电策略为null");
            return;
        }
        //AGV、AMR车辆根据充电策略添加到充电队列中
        chargerQueueService.createChargingQueue(strategy);
        agvChargingService.start();
        agvChargingService.stop(strategy);
        amrChargingService.start();
        amrChargingService.stop(strategy);
    }
}
