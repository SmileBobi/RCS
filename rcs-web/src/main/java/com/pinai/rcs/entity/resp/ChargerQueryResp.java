package com.pinai.rcs.entity.resp;

import com.pinai.rcs.entity.db.Charger;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("充电桩列表查询返回参数")
@Builder
public class ChargerQueryResp implements Serializable {

    @ApiModelProperty("充电桩列表")
    private List<Charger> list;

    @ApiModelProperty("充电桩总数")
    private int sum;

    @ApiModelProperty("充电桩启用数量")
    private int startCount;

    @ApiModelProperty("充电桩未启用数量")
    private int stopCount;
}
