package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.pinai.rcs.constant.VehicleMessagePath;
import com.pinai.rcs.factory.VehicleReceiveStrategyFactory;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleThreadMsgPO;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import com.pinai.rcs.service.netty.service.VehicleNettyReceiveMsgService;
import com.pinai.rcs.service.netty.service.VehicleNettySendMsgService;
import com.pinai.rcs.service.netty.service.VehicleThreadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class VehicleThreadServiceImpl implements VehicleThreadService {
    @Autowired
    private VehicleStateCacheService vehicleStateCacheService;

    @Autowired
    private VehicleNettySendMsgService nettySendMsgService;

    @Autowired
    private VehicleReceiveStrategyFactory vehicleReceiveStrategyFactory;

    /**
     * 指令执行线程池
     */
    private final ThreadPoolExecutor operationExecuteThreadPool
            = new ThreadPoolExecutor(100, 200, 1, TimeUnit.HOURS,
            new LinkedBlockingQueue<>(), ThreadFactoryBuilder.create().setNamePrefix("heartbeat-execute-").build());

    @Override
    public void createSendMsgToVehicleThread(String vehicleId, String deviceType) {
        VehicleThreadMsgPO vehicleThreadIdPo = new VehicleThreadMsgPO();
        vehicleThreadIdPo.setId(vehicleId);
        vehicleStateCacheService.setVehicleThreadMsg(vehicleThreadIdPo);
        Runnable runnable = () -> {
            while (true) {
                if (vehicleStateCacheService.getRcsToVehicleMsgQueue(vehicleId) == null) {
                    log.error("发送消息到车辆线程结束");
                    return;
                }
                try {
                    VehicleMsgBean vehicleMsgBean = vehicleStateCacheService.getRcsToVehicleMsgQueue(vehicleId).poll(24, TimeUnit.HOURS);
                    if (vehicleMsgBean != null) {
                        log.info("发送消息到车辆{}:[ {} ]",vehicleId,vehicleMsgBean.getContent());
                        if (vehicleStateCacheService.getVehicleThreadMsg(vehicleId).isExecute()) {
                            nettySendMsgService.msgSend(vehicleMsgBean, vehicleId);
                        }
                    }
                } catch (Exception e) {
                    log.error("vehicle[ {} ]、创建发送消息到车辆线程异常！", vehicleId, e);
                }
            }
        };
        operationExecuteThreadPool.execute(runnable);
    }

    @Override
    public void createSendVehicleMsgToRcsThread(String vehicleId, String deviceType) {
        VehicleThreadMsgPO vehicleThreadIdPo = new VehicleThreadMsgPO();
        vehicleThreadIdPo.setId(vehicleId);
        vehicleStateCacheService.setVehicleThreadMsg(vehicleThreadIdPo);
        Runnable runnable = () -> {
            while (true) {
                try {
                    if (vehicleStateCacheService.getVehicleToRcsMsgQueue(vehicleId) == null) {
                        log.error("发送车辆消息到 Rcs 线程结束");
                        return;
                    }
                    VehicleMsgBean vehicleMsgBean = vehicleStateCacheService.getVehicleToRcsMsgQueue(vehicleId).poll(24, TimeUnit.HOURS);
                    if (vehicleMsgBean != null) {
                        if (!vehicleMsgBean.getPath().equals(VehicleMessagePath.DRIVEUNIT_FRAME)) {
                            log.info("发送车辆消息到Rcs:[{}]",vehicleMsgBean);
                        }
                        if (vehicleStateCacheService.getVehicleThreadMsg(vehicleId).isExecute()) {
                            VehicleNettyReceiveMsgService strategy = vehicleReceiveStrategyFactory.getStrategy(deviceType);
                            strategy.msgReceive(vehicleMsgBean, vehicleId);
                        }
                    }
                } catch (Exception e) {
                    log.error("vehicle[ {} ]、创建发送车辆消息到 Rcs 线程异常！", vehicleId, e);
                }
            }
        };
        operationExecuteThreadPool.execute(runnable);
    }

    @Override
    public void killThread(String vehicleId) {
        VehicleThreadMsgPO vehicleThreadIdPo = new VehicleThreadMsgPO();
        vehicleThreadIdPo.setId(vehicleId);
        vehicleThreadIdPo.setExecute(false);
        vehicleStateCacheService.setVehicleThreadMsg(vehicleThreadIdPo);
    }
}
