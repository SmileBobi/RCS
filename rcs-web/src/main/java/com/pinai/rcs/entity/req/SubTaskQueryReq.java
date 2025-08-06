package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "子任务查询入参")
public class SubTaskQueryReq extends AbstractRestRequest {

    @ApiModelProperty(value = "主任务ID")
    @NotBlank(message = "主任务ID不能为空")
    private String taskId;

}
