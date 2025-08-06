package com.pinai.rcs.common.page;

import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "分页查询小车异常信息")
public class VehicleErrorRecordPageQuery extends AbstractPageQueryRestRequest {
    @ApiModelProperty(value = "车辆类型", required = false)
    private String deviceType;

    @ApiModelProperty(value = "异常类型", required = false)
    private String errorType;

    @ApiModelProperty(value = "状态", required = false)
    private Integer state;
}
