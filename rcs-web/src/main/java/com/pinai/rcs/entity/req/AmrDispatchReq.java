package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.entity.dto.AmrCommodityDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * amr调度要求的事情
 *
 * @author pinai
 * @date 2021/11/01
 */
@Data
@ApiModel(description = "amr调度指令")
public class AmrDispatchReq extends AbstractRestRequest {

    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    @NotBlank
    private String vehicleId;

    /**
     * θ
     */
    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    private Double theta;

    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    private Integer x;

    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    private Integer y;

    /**
     * 点的名字
     */
    @ApiModelProperty(value = "地图名称", required = true)
    @NotNull
    private String pointName;

    /**
     * amr商品dto列表
     */
    private List<AmrCommodityDto> amrCommodityDtoList;
}
