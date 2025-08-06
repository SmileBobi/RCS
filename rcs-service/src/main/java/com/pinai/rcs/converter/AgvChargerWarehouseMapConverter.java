package com.pinai.rcs.converter;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AgvChargerWarehouseMapConverter {

    AgvChargerWarehouseMapConverter INSTANCE = Mappers.getMapper(AgvChargerWarehouseMapConverter.class);

}
