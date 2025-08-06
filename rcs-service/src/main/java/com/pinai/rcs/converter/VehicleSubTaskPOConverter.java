package com.pinai.rcs.converter;

import com.pinai.rcs.entity.dto.AmrInstructionIssuedDto;
import com.pinai.rcs.netty.reply.VehicleSubTaskPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleSubTaskPOConverter {

    VehicleSubTaskPOConverter INSTANCE= Mappers.getMapper(VehicleSubTaskPOConverter.class);

    @Mappings(@Mapping(target = "generalType",source = "operationCode"))
    VehicleSubTaskPO VehicleSubTaskPO(AmrInstructionIssuedDto instructionIssuedDto);
}
