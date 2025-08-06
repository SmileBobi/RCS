package com.pinai.rcs.service.netty.service.impl;

import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.netty.reply.VehicleThreadMsgPO;
import com.pinai.rcs.service.netty.service.VehicleCreateConfigService;
import com.pinai.rcs.service.netty.service.VehicleStateCacheService;
import com.pinai.rcs.service.netty.service.VehicleThreadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VehicleCreateConfigServiceImpl implements VehicleCreateConfigService {

    @Autowired
    VehicleThreadService vehicleThreadService;
    @Autowired
    VehicleStateCacheService vehicleStateCacheService;

    @Override
    public void createConfigService(Vehicle vehicle) {
        VehicleThreadMsgPO vehicleThreadMsgPO = vehicleStateCacheService.getVehicleThreadMsg(vehicle.getVehicleId());
        if (vehicleThreadMsgPO == null) {
            vehicleStateCacheService.setRcsToVehicleMsgQueue(vehicle.getVehicleId());
            vehicleStateCacheService.setVehicleToRcsMsgQueue(vehicle.getVehicleId());
            vehicleThreadService.createSendMsgToVehicleThread(vehicle.getVehicleId(),vehicle.getDeviceType());
            vehicleThreadService.createSendVehicleMsgToRcsThread(vehicle.getVehicleId(),vehicle.getDeviceType());
        } else {
            vehicleThreadMsgPO.setExecute(true);
            vehicleStateCacheService.setVehicleThreadMsg(vehicleThreadMsgPO);
        }
    }
}
