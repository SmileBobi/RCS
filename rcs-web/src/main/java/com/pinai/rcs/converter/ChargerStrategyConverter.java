package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.ChargerStrategy;
import com.pinai.rcs.entity.db.Vehicle;
import com.pinai.rcs.entity.req.ChargerStrategyReq;
import com.pinai.rcs.entity.req.VehicleAddReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ChargerStrategyConverter {

    ChargerStrategyConverter INSTANCE = Mappers.getMapper(ChargerStrategyConverter.class);

    ChargerStrategy VehicleAddReq(ChargerStrategyReq strategyReq);

}
