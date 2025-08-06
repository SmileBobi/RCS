package com.pinai.rcs.converter;

import com.pinai.rcs.entity.db.TaskDO;
import com.pinai.rcs.entity.dto.*;
import com.pinai.rcs.entity.req.*;
import com.pinai.rcs.entity.resp.TaskQueryResp;
import com.pinai.rcs.entity.resp.TaskStatusNumResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskConverter {

    TaskConverter INSTANCE = Mappers.getMapper(TaskConverter.class);

    AgvTaskReceiveDto agvTaskReceiveReqToDto(AgvTaskReceiveReq agvTaskReceiveReq);

    @Mappings({
            @Mapping(target = "subTaskList", source = "amrSubTaskReceiveReqs")
    })
    AmrTaskReceiveDto amrTaskReceiveReqToDto(AmrTaskReceiveReq amrTaskReceiveReq);

    AmrSubTaskReceiveDto amrSubTaskReceiveReqToDto(AmrSubTaskReceiveReq amrSubTaskReceiveReq);

    @Mappings({
            @Mapping(target = "pageNo", source = "page.pageNo"),
            @Mapping(target = "pageSize", source = "page.pageSize")
    })
    TaskQueryDto taskQueryReqToDto(TaskQueryReq taskQueryReq);

    @Mappings({
            @Mapping(target = "taskStatus", source = "status"),
            @Mapping(target = "startTime", source = "startTime", dateFormat = "yyyy-MM-dd HH:mm:ss"),
            @Mapping(target = "finishTime", source = "finishTime", dateFormat = "yyyy-MM-dd HH:mm:ss")
    })
    TaskQueryResp taskQueryResultToResp(TaskQueryResult taskQueryResult);

    List<TaskQueryResp> taskQueryResultListToRespList(List<TaskQueryResult> taskQueryResults);

    TaskStatusNumResp taskStatusNumDtoToResp(TaskStatusNumDto taskStatusNumDto);

    ModifyTaskPriorityDto modifyTaskPriorityReqToDto(ModifyTaskPriorityReq modifyTaskPriorityReq);

}
