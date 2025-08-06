package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.entity.dto.VehicleDispatchDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

/**
 * 车辆调度转换器
 *
 * @author pinai
 * @date 2021/11/23
 */
@Mapper(componentModel = "spring")
public interface VehicleDispatchConverter {

    VehicleDispatchConverter INSTANCE = Mappers.getMapper(VehicleDispatchConverter.class);

    /**
     * 得到车辆信息
     * 获取车辆信息
     *
     * @param vehicle        车辆
     * @param vehicleCurrent 车辆当前的
     * @return {@link VehicleDispatchDto}
     */
    @Mappings({
            @Mapping(target = "vehicleId", source = "vehicle.vehicleId"),
            @Mapping(target = "state", source = "vehicle.state"),
            @Mapping(target = "enableState", source = "vehicle.enableState"),
            @Mapping(target = "deviceType", source = "vehicle.deviceType"),
            @Mapping(target = "energyLevel", source = "vehicleCurrent.energyLevel"),
            @Mapping(target = "angle", source = "vehicleCurrent.angle"),
            @Mapping(target = "shelfQrcode", source = "vehicleCurrent.shelfQrcode"),
            @Mapping(target = "podHeight", source = "vehicleCurrent.podHeight"),
            @Mapping(target = "velocity", source = "vehicleCurrent.velocity"),
            @Mapping(target = "currentState", source = "vehicleCurrent.state"),
            @Mapping(target = "robotState", source = "vehicleCurrent.robotState"),
            @Mapping(target = "x", source = "vehicleCurrent.x"),
            @Mapping(target = "y", source = "vehicleCurrent.y"),
    })
    VehicleDispatchDto getVehicleInfo(Vehicle vehicle, VehicleCurrent vehicleCurrent);

}
