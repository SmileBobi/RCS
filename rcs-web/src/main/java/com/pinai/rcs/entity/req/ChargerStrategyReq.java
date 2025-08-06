package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;

@Data
@ApiModel(description = "充电策略")
public class ChargerStrategyReq extends AbstractRestRequest {

    @ApiModelProperty(value = "主键id", required = true)
    private Long id;

    @ApiModelProperty(value = "车辆电量阈值上限", required = true)
    @Min(value = 0, message = "车辆电量阈值上限最小为0")
    @Max(value = 100, message = "车辆电量阈值上限最大为100")
    private int maxEqThreshold;

    @ApiModelProperty(value = "车辆电量阈值下限", required = true)
    @Min(value = 0, message = "车辆电量阈值下限最小为0")
    @Max(value = 100, message = "车辆电量阈值下限最大为100")
    private int minEqThreshold;

    @ApiModelProperty(value = "充电时长最大阈值：max(360m) = 6小时", required = true)
    @Min(value = 0, message = "充电时长最大阈值下限最小为0分钟")
    @Max(value = 360, message = "充电时长最大阈值下限最大为360分钟")
    private int maxTimeThreshold;

    @ApiModelProperty(value = "退出任务时长限制：max(360m) = 6小时", required = true)
    @Min(value = 0, message = "退出任务时长最小为0分钟")
    @Max(value = 360, message = "退出任务时长最大为360分钟")
    private int exitTaskTime;

}
