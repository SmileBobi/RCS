package com.pinai.rcs.entity.resp;

import com.pinai.rcs.entity.db.AmrCharger;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("Amr充电桩列表查询返回参数")
public class AmrChargerQueryResp implements Serializable {

    @ApiModelProperty("充电桩列表")
    private List<AmrCharger> list;

    @ApiModelProperty("充电桩总数")
    private int sum;

    @ApiModelProperty("充电桩启用数量")
    private int startCount;

    @ApiModelProperty("充电桩未启用数量")
    private int stopCount;
}
