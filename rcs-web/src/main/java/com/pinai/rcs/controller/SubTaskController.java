package com.pinai.rcs.controller;

import com.pinai.rcs.common.api.resp.RestResponse;
import com.pinai.rcs.converter.SubTaskConverter;
import com.pinai.rcs.entity.dto.PathDto;
import com.pinai.rcs.entity.dto.SubTaskQueryResult;
import com.pinai.rcs.entity.req.SubTaskQueryReq;
import com.pinai.rcs.entity.resp.SubTaskQueryResp;
import com.pinai.rcs.service.SubTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/subTask")
@Api(tags = "子任务管理")
public class SubTaskController {

    @Autowired
    private SubTaskService subTaskService;

    @PostMapping(value = "/queryByTaskId")
    public RestResponse<List<SubTaskQueryResp>> querySubTaskListByTaskId(
            @RequestBody @Validated SubTaskQueryReq subTaskQueryReq) {
        List<SubTaskQueryResult> resultList = subTaskService.querySubTasksByTaskId(subTaskQueryReq.getTaskId());
        return RestResponse.ok(SubTaskConverter.INSTANCE.subTaskQueriesToResps(resultList));
    }

    @ApiOperation(value = "查询所有运行中的子任务的路径")
    @PostMapping("/getPathDtos")
    public RestResponse getPathDtos(){
        List<PathDto> pathDtos = subTaskService.getPathDtos();
        return RestResponse.ok(pathDtos);
    }
}
