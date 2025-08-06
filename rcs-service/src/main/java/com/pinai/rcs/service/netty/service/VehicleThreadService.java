package com.pinai.rcs.service.netty.service;

public interface VehicleThreadService {
    /**
     * 创建发送消息到车辆线程
     *
     * @param vehicleId
     */
    public void createSendMsgToVehicleThread(final String vehicleId,String deviceType);

    /**
     * 创建发送车辆消息到 Rcs 线程
     *
     * @param vehicleId
     */
    public void createSendVehicleMsgToRcsThread(final String vehicleId,String deviceType);


    /**
     * 杀掉小车线程任务
     *
     * @param vehicleId 车辆标识
     */
    public void killThread(String vehicleId);
}
