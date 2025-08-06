package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.AmrPoint;
import com.pinai.rcs.entity.req.FixedPointAddReq;
import com.pinai.rcs.entity.req.FixedPointUpdateReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AmrFixedPointConverter {

    AmrFixedPointConverter INSTANCE = Mappers.getMapper(AmrFixedPointConverter.class);

    AmrPoint FPARToFixedPoint(FixedPointAddReq fixedPointAddReq);

    AmrPoint FPURToLinePath(FixedPointUpdateReq fixedPointUpdateReq);
}
