package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.req.AmrMapAddReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AmrMapConverter {

    AmrMapConverter INSTANCE = Mappers.getMapper(AmrMapConverter.class);

    AmrMap AMARToAmrMap(AmrMapAddReq amrMapAddReq);
}
