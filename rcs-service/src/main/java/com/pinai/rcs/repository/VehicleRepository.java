package com.pinai.rcs.repository;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pinai.rcs.entity.db.Vehicle;

import java.util.List;

public interface VehicleRepository extends IService<Vehicle> {

    Vehicle getVehicleByVehicleId(String vehicleId);

    List<Vehicle> getIdleVehicleList();

    List<Vehicle> getVehicleList();

    List<Vehicle> getEnableVehicleList();

    List<Vehicle> getAgvList();

    int assignTaskToVehicle(String vehicleId, String taskId);

    int updateSubTaskInfo(String vehicleId, String subTaskId);

    int updateVehicleTaskComplete(String vehicleId);

    int updateVehicleState(String vehicleId, String oldState, String newState);

    int updateVehicleState(String vehicleId, String state);
}
