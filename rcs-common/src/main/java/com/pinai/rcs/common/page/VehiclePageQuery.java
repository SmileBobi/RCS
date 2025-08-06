package com.pinai.rcs.common.page;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class VehiclePageQuery extends AbstractPageQueryRestRequest {

    @ApiModelProperty(value = "AGV编号", required = false)
    private String vehicleId;

    @ApiModelProperty(value = "AGV状态", required = false)
    private String state;

    @ApiModelProperty(value = "车辆创建时间开始区间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "车辆创建时间开始后区间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
