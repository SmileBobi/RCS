package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.entity.req.EnclosureUpdateReq;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface EnclosureConverter {

    EnclosureConverter INSTANCE = Mappers.getMapper(EnclosureConverter.class);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "name", source = "name"),
    })
    AmrEnclosure EURToEnclosure(EnclosureUpdateReq enclosureUpdateReq);
}
