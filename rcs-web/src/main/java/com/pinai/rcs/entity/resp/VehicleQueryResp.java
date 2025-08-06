package com.pinai.rcs.entity.resp;

import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.entity.db.Vehicle;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@ApiModel("车辆列表")
@Builder
public class VehicleQueryResp {

    @ApiModelProperty("车辆总数")
    private int sum;

    @ApiModelProperty("车辆启用数量")
    private long startCount;

    @ApiModelProperty("车辆未启用数量")
    private long stopCount;

    @ApiModelProperty("车辆分页结果")
    private PageResult<Vehicle> pageResul;
}
