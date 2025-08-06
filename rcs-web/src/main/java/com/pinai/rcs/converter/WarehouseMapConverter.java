package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.WarehouseMap;
import com.pinai.rcs.entity.req.WarehouseMapAddReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface WarehouseMapConverter {

    WarehouseMapConverter INSTANCE = Mappers.getMapper(WarehouseMapConverter.class);

    WarehouseMap WarsehouseMapAddReq(WarehouseMapAddReq warehouseMapReq);
}
