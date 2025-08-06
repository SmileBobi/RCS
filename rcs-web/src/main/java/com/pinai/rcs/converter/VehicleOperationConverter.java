package com.pinai.rcs.converter;

import com.pinai.rcs.entity.req.VehicleInstructionTaskReq;
import com.pinai.rcs.netty.reply.VehicleOperationFeedback;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleOperationConverter {
    VehicleOperationConverter INSTANCE = Mappers.getMapper(VehicleOperationConverter.class);

    @Mappings({@Mapping(target = "agvId",source = "vehicleId")})
    VehicleOperationFeedback VehicleOperationFeedback(VehicleInstructionTaskReq req);
}
