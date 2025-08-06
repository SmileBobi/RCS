package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.AmrCharger;
import com.pinai.rcs.entity.req.AmrChargerReq;
import com.pinai.rcs.entity.req.ChargerStateReq;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AmrChargerConverter {

    AmrChargerConverter INSTANCE = Mappers.getMapper(AmrChargerConverter.class);

    @Mappings({@Mapping(source = "state",target = "state")})
    AmrCharger chargerAddReq(AmrChargerReq chargerReq);

    AmrCharger chargerStateReq(ChargerStateReq chargerStateReq);
}
