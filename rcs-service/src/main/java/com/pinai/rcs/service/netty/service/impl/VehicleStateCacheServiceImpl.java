package com.pinai.rcs.service.netty.service.impl;

import com.pinai.rcs.netty.reply.VehicleMsgBean;
import com.pinai.rcs.netty.reply.VehicleReturnMsgPO;
import com.pinai.rcs.netty.reply.VehicleThreadMsgPO;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import io.netty.channel.Channel;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class VehicleStateCacheServiceImpl implements VehicleStateCacheService {
    /**
     * 保存车辆通讯信息
     */
    private static final Map<String, VehicleReturnMsgPO> VEHICLE_INFO_MAP = new ConcurrentHashMap<>(16);

    /**
     * 小车线程信息
     */
    private static ConcurrentHashMap<String, VehicleThreadMsgPO> vehicleThreadMsgPOMap = new ConcurrentHashMap<>();

    /**
     * rcs 到车辆消息队列
     */
    private static ConcurrentHashMap<String, LinkedBlockingQueue<VehicleMsgBean>> rcsToVehicleMsgQueue = new ConcurrentHashMap();

    /**
     * 车辆到 Rcs 消息队列
     */
    private static ConcurrentHashMap<String, LinkedBlockingQueue<VehicleMsgBean>> vehicleToRcsMsgQueue = new ConcurrentHashMap();

    @Override
    public void setVehicleConnectionInfo(VehicleReturnMsgPO vehicleInfo) {
        VEHICLE_INFO_MAP.put(vehicleInfo.getVehicleId(), vehicleInfo);
    }

    @Override
    public VehicleReturnMsgPO getConnectionInfoByChannel(Channel channel) {
        for (Map.Entry<String, VehicleReturnMsgPO> entry : VEHICLE_INFO_MAP.entrySet()) {
            if (entry.getValue().getChannel().equals(channel)) {
                return entry.getValue();
            }
        }
        return null;
    }

    @Override
    public VehicleReturnMsgPO getConnectionInfoByChannel(String vehicleId) {
        return VEHICLE_INFO_MAP.get(vehicleId);
    }

    @Override
    public void removeVehicleConnectionInfo(String vehicleId) {
        VEHICLE_INFO_MAP.remove(vehicleId);
    }

    @Override
    public VehicleThreadMsgPO getVehicleThreadMsg(String VehicleId) {
        return vehicleThreadMsgPOMap.get(VehicleId);
    }

    @Override
    public void setVehicleThreadMsg(VehicleThreadMsgPO vehicleThreadIdPo) {
        vehicleThreadMsgPOMap.put(vehicleThreadIdPo.getId(), vehicleThreadIdPo);
    }

    @Override
    public void setVehicleToRcsMsgQueue(String vehicleId) {
        vehicleToRcsMsgQueue.put(vehicleId, new LinkedBlockingQueue<>(100));
    }

    @Override
    public LinkedBlockingQueue<VehicleMsgBean> getVehicleToRcsMsgQueue(String vehicleId) {
        return vehicleToRcsMsgQueue.get(vehicleId);
    }

    @Override
    public void setRcsToVehicleMsgQueue(String vehicleId) {
        rcsToVehicleMsgQueue.put(vehicleId, new LinkedBlockingQueue<>(100));
    }

    @Override
    public LinkedBlockingQueue<VehicleMsgBean> getRcsToVehicleMsgQueue(String vehicleId) {
        return rcsToVehicleMsgQueue.get(vehicleId);
    }

}
