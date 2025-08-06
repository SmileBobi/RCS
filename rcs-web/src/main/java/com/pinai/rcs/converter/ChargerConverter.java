package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.Charger;
import com.pinai.rcs.entity.req.ChargerReq;
import com.pinai.rcs.entity.req.ChargerStateReq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ChargerConverter {

    ChargerConverter INSTANCE = Mappers.getMapper(ChargerConverter.class);

    Charger chargerAddReq(ChargerReq chargerReq);

    Charger chargerStateReq(ChargerStateReq chargerStateReq);
}
