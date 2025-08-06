package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TaskOperationStatusChangeReq extends AbstractRestRequest {

    @NotNull(message = "设备类型不能为空")
    private String deviceType;

    @NotNull(message = "任务操作状态不能为空")
    private String status;

}
