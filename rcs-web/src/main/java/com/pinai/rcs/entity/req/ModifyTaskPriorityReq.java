package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.utils.ParamUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "修改任务优先级入参")
public class ModifyTaskPriorityReq extends AbstractRestRequest {

    @ApiModelProperty(value = "任务ID")
    private List<String> taskIds;

    @ApiModelProperty(value = "优先级")
    private Integer priority;

    @Override
    public void checkInput() {
        super.checkInput();
        ParamUtil.notEmpty(taskIds, "任务ID不能为空");
        ParamUtil.notNull(priority, "优先级不能为空");
    }
}
