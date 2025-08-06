package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.validator.TypeValidator;
import com.pinai.rcs.constant.DeviceTypeEnum;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 车辆任务要求
 *
 * @author pinai
 * @date 2021/11/18
 */
@Data
@ApiModel(value = "车辆调度任务请求参数")
public class AgvVehicleTaskReq extends BaseVehicleTaskReq {

    @ApiModelProperty(value = "货架二维码")
    @NotBlank(message = "货架二维码不能为空")
    private String shelfQrCode;

    @ApiModelProperty(value = "AGV充电方向")
    private int chargingOrientation;

    @ApiModelProperty(value = "AGV路径集合")
    private List<Coordinate> steps;
}
