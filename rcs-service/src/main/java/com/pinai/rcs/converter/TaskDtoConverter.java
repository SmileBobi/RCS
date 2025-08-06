package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TaskDtoConverter {

    TaskDtoConverter INSTANCE = Mappers.getMapper(TaskDtoConverter.class);

    @Mappings({
            @Mapping(target = "shelfCode", source = "shelfId")
    })
    TaskDO agvTaskReceiveDtoToTaskDo(AgvTaskReceiveDto agvTaskReceiveDto, @MappingTarget TaskDO taskDO);

    TaskDO amrTaskReceiveDtoToTaskDo(AmrTaskReceiveDto amrTaskReceiveDto, @MappingTarget TaskDO taskDO);

    TaskDO aloneMoveTaskReceiveDtoToTaskDo(AloneMoveTaskReceiveDto aloneMoveTaskReceiveDto, @MappingTarget TaskDO taskDO);

    TaskDO chargeTaskReceiveDtoToTaskDo(ChargeTaskReceiveDto chargeTaskReceiveDto, @MappingTarget TaskDO taskDO);

    TaskDO stopChargeTaskReceveiDtoToTaskDo(StopChargeTaskReceiveDto stopChargeTaskReceiveDto, @MappingTarget TaskDO taskDO);

    TaskQueryResult taskQueryResultDoToDto(TaskDO taskDO);
}
