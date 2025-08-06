package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.PointDO;
import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.entity.dto.RealTimeAMRVehicleDto;
import com.pinai.rcs.entity.dto.RealTimeVehicleDto;
import com.pinai.rcs.netty.reply.Coordinate;
import com.pinai.rcs.netty.reply.VehicleHeartbeatFeedback;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleCurrentConverter {
    VehicleCurrentConverter INSTANCE = Mappers.getMapper(VehicleCurrentConverter.class);

    @Mappings({
            @Mapping(target = "vehicleId", source = "agvId"),
            @Mapping(target = "robotState", source = "robotState")
    })
    VehicleCurrent saveHeartbeatInfo(VehicleHeartbeatFeedback feedback);

    @Mappings({
            @Mapping(target = "id", source = "vehicleCurrent.vehicleId"),
            @Mapping(target = "pointId", source = "pointDO.id"),
            @Mapping(target = "shelfQrcode", source = "vehicleCurrent.shelfQrcode"),
            @Mapping(target = "angle", source = "vehicleCurrent.angle"),
            @Mapping(target = "x", source = "vehicleMapPoint.x"),
            @Mapping(target = "y", source = "vehicleMapPoint.y"),
            @Mapping(target = "length", source = "pointDO.length"),
            @Mapping(target = "width", source = "pointDO.width"),
            @Mapping(target = "state", source = "vehicleCurrent.state"),
            @Mapping(target = "energyLevel", source = "vehicleCurrent.energyLevel")
    })
    RealTimeVehicleDto toRTVDto(PointDO pointDO, VehicleCurrent vehicleCurrent, Coordinate vehicleMapPoint);

    @Mappings({
            @Mapping(target = "id", source = "vehicleCurrent.vehicleId"),
            @Mapping(target = "angle", source = "vehicleCurrent.angle"),
            @Mapping(target = "x", source = "coordinate.x"),
            @Mapping(target = "y", source = "coordinate.y"),
            @Mapping(target = "state", source = "vehicleCurrent.state"),
            @Mapping(target = "energyLevel", source = "vehicleCurrent.energyLevel")
    })
    RealTimeAMRVehicleDto toAMRDto(VehicleCurrent vehicleCurrent,Coordinate coordinate);
}
