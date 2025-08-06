package com.pinai.rcs.service.netty.service;

import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleReturnMsgPO;
import com.pinai.rcs.netty.reply.VehicleThreadMsgPO;
import io.netty.channel.Channel;

import java.util.concurrent.LinkedBlockingQueue;

public interface VehicleStateCacheService {

    /**
     * 保存车辆通讯信息
     *
     * @param vehicleInfo
     */
    void setVehicleConnectionInfo(VehicleReturnMsgPO vehicleInfo);

    /**
     * 根据channel查找车辆通讯
     *
     * @param channel
     * @return
     */
    VehicleReturnMsgPO getConnectionInfoByChannel(Channel channel);

    /**
     * 根据车辆id查找车辆通讯
     *
     * @param vehicleId
     * @return
     */
    VehicleReturnMsgPO getConnectionInfoByChannel(String vehicleId);

    /**
     * 根据车辆id删除车辆通讯
     *
     * @param vehicleId
     * @return
     */
    void removeVehicleConnectionInfo(String vehicleId);

    /**
     * 根据小车id获取小车线程id
     */
    public VehicleThreadMsgPO getVehicleThreadMsg(String VehicleId);

    /**
     * 放入小车线程id
     */
    public void setVehicleThreadMsg(VehicleThreadMsgPO vehicleThreadIdPo);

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
    LinkedBlockingQueue<VehicleMsgBean> getVehicleToRcsMsgQueue(String vehicleId);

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
    LinkedBlockingQueue<VehicleMsgBean> getRcsToVehicleMsgQueue(String vehicleId);

}
