package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Shelf;
import com.pinai.rcs.entity.dto.ShelfQueryDto;
import com.pinai.rcs.entity.req.ShelfAddReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ShelfConverter {

    ShelfConverter INSTANCE = Mappers.getMapper(ShelfConverter.class);

    Shelf ShelfAddReq(ShelfAddReq userReq);

    ShelfQueryDto ShelfQueryDtoAddReq(Shelf shelf);
}
