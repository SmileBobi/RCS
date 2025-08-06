package com.pinai.rcs.service;

import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.channel.Channel;

import java.util.concurrent.LinkedBlockingQueue;

/**
 * 车辆消息队列缓存服务
 *
 * @author pinai
 * @date 2021/10/13
 */
public interface VehicleMsgQueueCacheService<T> {
    /**
     * 设置车辆到 Rcs 消息队列
     *
     * @param vehicleId
     */
    void setVehicleToRcsMsgQueue(String vehicleId);

    /**
     * 获取车辆到 Rcs 消息队列
     *
     * @param vehicleId
     * @return
     */
    LinkedBlockingQueue<T> getVehicleToRcsMsgQueue(String vehicleId);

    /**
     * 将 Rcs 设置为车辆消息队列
     *
     * @param vehicleId
     */
    void setRcsToVehicleMsgQueue(String vehicleId);

    /**
     * 获取 Rcs 到车辆消息队列
     *
     * @param vehicleId
     * @return
     */
    LinkedBlockingQueue<T> getRcsToVehicleMsgQueue(String vehicleId);
}
