package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.req.VehicleAddReq;
import com.pinai.rcs.entity.req.VehicleUpdateReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleConverter {

    VehicleConverter INSTANCE = Mappers.getMapper(VehicleConverter.class);

    Vehicle VehicleAddReq(VehicleAddReq userReq);

    Vehicle VehicleUpdateReq(VehicleUpdateReq userReq);
}
