package com.pinai.rcs.event;

import com.pinai.rcs.common.event.EventConsume;
import com.pinai.rcs.common.event.EventHandler;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.constant.IdentifierConstant;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.service.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EventConsume(identifier = IdentifierConstant.VEHICLE_HEARTBEAT)
public class MyApplicationListener implements EventHandler<VehicleCurrent> {
    @Autowired
    private WebSocketServer webSocketServer;

    /**
     * 通知地图处理车辆的坐标
     *
     * @param data 数据
     * @return boolean
     */
    @Override
    public boolean process(VehicleCurrent data) {
        //log.debug("当前通知的事件信息，{}", data);
        String deviceType = data.getDeviceType();
        if (deviceType.equals(DeviceTypeEnum.AGV.getDeviceType()) && webSocketServer.IsMapEnable()) {
            webSocketServer.GetRealTimeData(data);
        }
        if (deviceType.equals(DeviceTypeEnum.AMR.getDeviceType()) && webSocketServer.IsAMRMapEnable()) {
            webSocketServer.GetRealTimeAMRData(data);
        }
        return true;
    }
}
