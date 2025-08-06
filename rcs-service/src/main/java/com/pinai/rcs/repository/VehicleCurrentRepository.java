package com.pinai.rcs.repository;

import com.pinai.rcs.entity.db.VehicleCurrent;

import java.util.List;

public interface VehicleCurrentRepository {

    VehicleCurrent getVehicleCurrentInfoById(String vehicleId);

    /**
     * 根据车辆ID获取所有车辆实时信息
     *
     * @param vehicleIds 车辆ID列表
     * @return 车辆实时信息
     */
    List<VehicleCurrent> getVehicleCurrentInfo(List<String> vehicleIds);

    /**
     * 获取所有车辆
     */
    List<VehicleCurrent> getAllVehicle();

}
