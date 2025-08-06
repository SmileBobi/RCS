package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(description = "查询不同任务车辆信息")
public class VehicleNumQueryReq {

    @ApiModelProperty(value = "车辆类型")
    private String deviceType;

    @ApiModelProperty(value = "车辆状态")
    private List<String> vehicleState;
}
