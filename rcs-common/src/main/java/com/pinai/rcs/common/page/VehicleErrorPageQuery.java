package com.pinai.rcs.common.page;

import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "分页查询小车异常信息")
public class VehicleErrorPageQuery extends AbstractPageQueryRestRequest {
    @ApiModelProperty(value = "异常编号", required = false)
    private String errorCode;

    @ApiModelProperty(value = "异常类型", required = false)
    private String errorType;

    @ApiModelProperty(value = "异常等级", required = false)
    private Integer errorGrade;
}
