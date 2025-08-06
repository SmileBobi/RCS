package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.entity.dto.AgvTaskAlgDto;
import com.pinai.rcs.entity.dto.AmrTaskAlgDto;
import com.pinai.rcs.entity.dto.VehicleAlgDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AlgConverter {

    AlgConverter INSTANCE = Mappers.getMapper(AlgConverter.class);

    @Mappings({
            @Mapping(target = "vehicleId", source = "vehicle.vehicleId"),
            @Mapping(target = "state", source = "vehicle.state"),
            @Mapping(target = "shelfId", source = "vehicleCurrent.shelfId"),
            @Mapping(target = "realState", source = "vehicleCurrent.state"),
            @Mapping(target = "angle", source = "vehicleCurrent.angle"),
            @Mapping(target = "velocity", source = "vehicleCurrent.velocity"),
            @Mapping(target = "x", source = "vehicleCurrent.x"),
            @Mapping(target = "y", source = "vehicleCurrent.y"),
            @Mapping(target = "taskId", source = "vehicle.taskId"),
            @Mapping(target = "subTaskId", source = "vehicle.subTaskId"),
            @Mapping(target = "deviceType", source = "vehicle.deviceType"),
            @Mapping(target = "shelfQrCode", source = "vehicleCurrent.shelfQrcode")
    })
    VehicleAlgDto vehicleConverter(Vehicle vehicle, VehicleCurrent vehicleCurrent);

    AgvTaskAlgDto taskToAlgDto(TaskDO taskDO);

    @Mappings({
            @Mapping(target = "taskId", source = "task.taskId"),
            @Mapping(target = "mapId", source = "task.mapId"),
            @Mapping(target = "shelfCode", source = "task.shelfCode"),
            @Mapping(target = "deviceType", source = "task.deviceType"),
            @Mapping(target = "priority", source = "task.priority"),
            @Mapping(target = "transferType", source = "task.transferType"),
            @Mapping(target = "taskType", source = "task.taskType"),
            @Mapping(target = "status", source = "task.status"),
            @Mapping(target = "vehicleId", source = "task.vehicleId"),
            @Mapping(target = "shelfPointId", source = "shelf.pointId"),
            @Mapping(target = "shelfState", source = "shelf.state"),
            @Mapping(target = "shelfX", source = "shelf.x"),
            @Mapping(target = "shelfY", source = "shelf.y")
    })
    AgvTaskAlgDto taskToAlgDto(TaskDO task, Shelf shelf);

    AmrTaskAlgDto amrTaskToAlgDto(TaskDO taskDO);

}
