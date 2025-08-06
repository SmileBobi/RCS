package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.validator.TypeValidator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(description = "AMR充电桩")
public class AmrChargerReq extends AbstractRestRequest {

    @ApiModelProperty(value = "主键id", required = false)
    private String id;

    @ApiModelProperty(value = "点编号", required = true)
    @NotNull
    private String pointId;

    @ApiModelProperty(value = "地图主键", required = true)
    @NotNull
    private Long mapId;

    @ApiModelProperty(value = "充电桩名称", required = true)
    @NotNull
    @NotBlank
    @Length(min = 2, max = 10)
    private String chargerName;

    @ApiModelProperty(value = "型号", required = true)
    @NotNull
    @NotBlank
    @Length(min = 2, max = 10)
    private String model;

    @ApiModelProperty(value = "设备状态：00：工作中（正在充电）；01：空闲；02：异常;03:待充电(已安排充电对接的小车,正在路上);04 关机;禁用状态下: 05 正常;06 报废", required = true)
    @NotNull
    @NotBlank
    @TypeValidator(value = {"00", "01", "02", "03", "04", "05", "06"}, message = "请选择正确的设备状态")
    private String state;
}
