package com.pinai.rcs.entity.req;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.validator.TypeValidator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Date;

@Data
@ApiModel(description = "新建车辆信息")
public class VehicleAddReq extends AbstractRestRequest {

    @ApiModelProperty(value = "车辆IP", required = true)
    @Pattern(regexp = "^((\\d|[1-9]\\d|1\\d\\d|2[0-4]\\d|25[0-5])\\.){3}(\\d|[1-9]\\d|1\\d\\d|2[0-4]\\d|25[0-5])$")
    private String vehicleIp;

    @ApiModelProperty(value = "车辆型号", required = true)
    @NotNull
    private Long modelId;

    @ApiModelProperty(value = "车辆序列号", required = true)
    private String serialNumber;

    @ApiModelProperty(value = "设备类型", required = true)
    @NotNull
    @NotBlank
    @TypeValidator(value = {"1", "2"}, message = "请输入正确的车辆状态")
    private String deviceType;


    @ApiModelProperty(value = "创建用户名称", required = true)
    @NotNull
    @NotBlank
    private String createUser;
}
