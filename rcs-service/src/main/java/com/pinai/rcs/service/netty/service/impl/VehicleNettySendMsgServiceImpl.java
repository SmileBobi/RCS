package com.pinai.rcs.service.netty.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.common.VehicleMsgFactory;
import com.pinai.rcs.constant.VehicleOperationCode;
import com.pinai.rcs.netty.reply.*;
import com.pinai.rcs.service.netty.service.VehicleMsgCacheService;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import com.pinai.rcs.service.netty.service.VehicleNettySendMsgService;
import io.netty.channel.ChannelFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VehicleNettySendMsgServiceImpl<T> implements VehicleNettySendMsgService<T> {

    @Autowired
    private VehicleStateCacheService vehicleStateCacheService;

    @Autowired
    private VehicleMsgCacheService vehicleMsgCacheService;

    /**
     * 任务分析
     * @param vehicleId         车辆标识
     * @param operationFeedback 操作反馈
     * @param subTaskPO         子任务
     * @return
     */
    @Override
    public boolean analysisTask(String vehicleId, VehicleOperationFeedback operationFeedback, VehicleSubTaskPO subTaskPO) {
        log.info("车辆任务分析:{}",operationFeedback.getOperationCode());
        String time = vehicleMsgCacheService.getVehiclePauseMsg(vehicleId);

        if (StrUtil.isNotBlank(time) && !VehicleOperationCode.STOP_CHARGE.equals(subTaskPO.getGeneralType()) && !VehicleOperationCode.RECOVER.equals(subTaskPO.getGeneralType())) {
            //暂停中只支持停止充电命令、恢复命令
            return false;
        }

        if (StrUtil.isBlank(time) && VehicleOperationCode.PAUSE.equals(operationFeedback.getOperationCode())) {
            vehicleMsgCacheService.setVehiclePauseMsg(vehicleId, DateUtil.now());
        }

        VehicleSubTaskPO vehicleTask = vehicleMsgCacheService.getVehicleTask(vehicleId);
        //暂停或者恢复
        if (VehicleOperationCode.PAUSE.equals(subTaskPO.getGeneralType()) || VehicleOperationCode.RECOVER.equals(subTaskPO.getGeneralType())) {
            subTaskPO = vehicleTask;
            if (subTaskPO == null) {
                log.info("调度车辆失败、没有查询到车辆上次任务");
                return false;
            }
        }
        //任务恢复
        if (StrUtil.isNotBlank(time) && VehicleOperationCode.RECOVER.equals(operationFeedback.getOperationCode())) {
            vehicleMsgCacheService.delVehiclePauseMsg(vehicleId);
        }
        //推送子任务至缓存
        if (!VehicleOperationCode.QUERY_PROGRAM.equals(operationFeedback.getOperationCode())) {
            log.info("推送子任务至缓存:{}",subTaskPO);
            vehicleMsgCacheService.saveVehicleTask(subTaskPO, vehicleId);
        }
        boolean insertQueueResult = pushMsgToVehicleQueue(VehicleMsgFactory.initAgvSendMessage(operationFeedback), vehicleId);
        if (insertQueueResult) {
            log.info("指令下发：[{}]", JSONObject.toJSONString(operationFeedback));
            return true;
        }
        return false;
    }


    @Override
    public boolean pushMsgToVehicleQueue(VehicleMsgBean vehicleMsgBean, String vehicleId) {
        try {
            if (vehicleStateCacheService.getRcsToVehicleMsgQueue(vehicleId) != null) {
                return vehicleStateCacheService.getRcsToVehicleMsgQueue(vehicleId).offer(vehicleMsgBean);
            }
        } catch (Exception e) {
            log.error("推送到 redis 失败或 json 解码失败", e);
            return Boolean.FALSE;
        }
        return Boolean.FALSE;
    }


    @Override
    public boolean msgSend(T message, String vehicleId) {
        final boolean[] sendflag = {true};
        VehicleReturnMsgPO vehicleReturnMsgPO = vehicleStateCacheService.getConnectionInfoByChannel(vehicleId);
        if (vehicleReturnMsgPO != null) {
            vehicleReturnMsgPO.getChannel().writeAndFlush(message).addListener((ChannelFuture writeFuture) -> {
                if (writeFuture.isSuccess()) {
                    log.info("消息发送vehicleId:{}成功",vehicleId);
                    sendflag[0] = true;
                } else {
                    log.info("vehicleId:" + vehicleId + " 发送失败:" + message);
                    sendflag[0] = false;
                }
            });
            return sendflag[0];
        }
        return true;
    }
}
