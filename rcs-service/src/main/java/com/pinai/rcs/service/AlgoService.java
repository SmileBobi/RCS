package com.pinai.rcs.service;

import com.pinai.rcs.entity.dto.AgvTaskAlgDto;
import com.pinai.rcs.entity.dto.AmrTaskAlgDto;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import com.pinai.rcs.netty.reply.Coordinate;

import java.util.List;

public interface AlgoService {

    /**
     * 获取所有启用中的车辆信息，包括实时信息
     */
    List<VehicleAlgDto> getIdleVehicles();

    /**
     * 获取指定车辆 ID 信息
     *
     * @param vehicleId 车辆ID
     */
    VehicleAlgDto getVehicleInfo(String vehicleId);

    /**
     * 获取待处理的 AGV 任务
     */
    List<AgvTaskAlgDto> getPendingAgvTasks();

    /**
     * 获取待处理的 AMR 任务
     */
    List<AmrTaskAlgDto> getPendingAmrTasks();

    /**
     * 获取所有启用中的车辆
     *
     * @return 获取车辆集合
     */
    List<VehicleAlgDto> getAllVehicle();

    /**
     * 获取所有启用中的AGV车辆
     *
     * @return AGV车辆集合
     */
    List<VehicleAlgDto> getAllAgv();

}
