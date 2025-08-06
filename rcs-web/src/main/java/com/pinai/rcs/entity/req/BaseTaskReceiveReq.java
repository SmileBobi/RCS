package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.constant.TaskPriorityEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "任务接口基类")
public class BaseTaskReceiveReq extends AbstractRestRequest {

    @ApiModelProperty(value = "外部订单号", required = true)
    @NotBlank(message = "外部订单号不能为空")
    private String orderId;
    
    @ApiModelProperty(value = "优先级")
    private Integer priority = TaskPriorityEnum.MIDDLE.getPriority();
}
