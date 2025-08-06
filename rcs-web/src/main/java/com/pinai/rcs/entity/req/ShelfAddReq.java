package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(description = "新建货架信息")
public class ShelfAddReq extends AbstractRestRequest {

//    @ApiModelProperty(value = "仓库ID", required = true)
//    @NotNull
//    @NotBlank
//    private String warehouseId;

    @ApiModelProperty(value = "货架类型", required = true)
    @NotNull
    @NotBlank
    private String type;

    @ApiModelProperty(value = "货架编号", required = true)
    @NotNull
    @NotBlank
    private String shelfCode;

    @ApiModelProperty(value = "二维码", required = true)
    @NotNull
    @NotBlank
    private String qrCode;

    @ApiModelProperty(value = "启用状态", required = true)
    @NotNull
    @NotBlank
    private String enabled;

    @ApiModelProperty(value = "货架状态", required = true)
    @NotNull
    @NotBlank
    private String state;

    @ApiModelProperty(value = "创建用户名称", required = true)
    @NotNull
    @NotBlank
    private String creater;
}
