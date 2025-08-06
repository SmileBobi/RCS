package com.pinai.rcs.service.netty.service.runnable;

import com.pinai.rcs.service.VehicleCurrentService;
import com.pinai.rcs.service.VehicleService;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class VehicleInitRunnable implements Runnable {
    @Autowired
    private VehicleCurrentService vehicleCurrentService;

    @Autowired
    private VehicleService vehicleService;

    @Override
    public void run() {
        //清除所有车辆的实时信息
        vehicleCurrentService.delVehicleCurrentInfo();
        vehicleService.deactivateAllVehicles();
    }
}
