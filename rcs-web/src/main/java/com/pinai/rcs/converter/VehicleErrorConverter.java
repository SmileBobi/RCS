package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.VehicleError;
import com.pinai.rcs.entity.db.VehicleErrorRecord;
import com.pinai.rcs.entity.req.VehicleErrorAddReq;
import com.pinai.rcs.entity.req.VehicleErrorRecordAddReq;
import com.pinai.rcs.entity.req.VehicleErrorUpdateReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleErrorConverter {

    VehicleErrorConverter INSTANCE = Mappers.getMapper(VehicleErrorConverter.class);

    VehicleError VEARToVehicleError(VehicleErrorAddReq vehicleErrorAddReq);

    VehicleError VEURToVehicleError(VehicleErrorUpdateReq vehicleErrorUpdateReq);

    VehicleErrorRecord VERAToVehicleErrorRecord(VehicleErrorRecordAddReq vehicleErrorRecordAddReq);
}
