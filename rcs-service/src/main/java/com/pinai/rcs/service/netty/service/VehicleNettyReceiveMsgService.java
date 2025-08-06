package com.pinai.rcs.service.netty.service;

public interface VehicleNettyReceiveMsgService<T> {
    /**
     * 处理车辆反馈信息
     *
     * @param message
     * @param vehicleId
     */
    void msgReceive(T message, String vehicleId);
}
