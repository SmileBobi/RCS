package com.pinai.rcs.converter;

import com.pinai.rcs.entity.dto.SubTaskQueryResult;
import com.pinai.rcs.entity.resp.SubTaskQueryResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SubTaskConverter {

    SubTaskConverter INSTANCE = Mappers.getMapper(SubTaskConverter.class);

    @Mappings({
            @Mapping(target = "subTaskType", source = "taskType"),
            @Mapping(target = "subTaskStatus", source = "status"),
            @Mapping(target = "startTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "finishTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    })
    SubTaskQueryResp subTaskQueryDtoToResp(SubTaskQueryResult subTaskQueryResult);

    List<SubTaskQueryResp> subTaskQueriesToResps(List<SubTaskQueryResult> subTaskQueryResults);

}
