package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "移动指令")
public class MoveReq extends AbstractRestRequest {
    private String vehicleId;
    private int x;
    private int y;
}
