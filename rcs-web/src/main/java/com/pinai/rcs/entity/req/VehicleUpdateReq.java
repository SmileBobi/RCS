package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.validator.TypeValidator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "修改车辆信息")
public class VehicleUpdateReq extends AbstractRestRequest {

    @ApiModelProperty(value = "update：车辆id", required = true)
    @NotNull
    private Long id;

    @ApiModelProperty(value = "AGV状态：executing:执行任务中；idle:空闲；charging：充电；needCharge:待充电(不接受任何除充电以外任务)：error：错误；maintain:维护中；onhook，未启用；scrap：报废", required = true)
    @NotNull
    @NotBlank
    @TypeValidator(value = {"idle", "executing", "charging", "needCharge", "error", "maintain", "onhook", "scrap"}, message = "请输入正确的车辆状态")
    private String state;

    @ApiModelProperty(value = "设备类型", required = true)
    @NotNull
    @NotBlank
    @TypeValidator(value = {"1", "2"}, message = "请输入正确的车辆状态")
    private String deviceType;

    @ApiModelProperty(value = "修改人", required = true)
    @NotNull
    @NotBlank
    private String updateUser;
}
