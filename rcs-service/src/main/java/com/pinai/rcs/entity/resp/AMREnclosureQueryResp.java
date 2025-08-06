package com.pinai.rcs.entity.resp;

import com.pinai.rcs.entity.db.AmrEnclosure;
import com.pinai.rcs.netty.reply.Coordinate;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "AMR围栏初始化返参")
public class AMREnclosureQueryResp {

    @ApiModelProperty(value = "围栏数据")
    private List<AmrEnclosure> enclosures;

    @ApiModelProperty(value = "转后canvas围栏数据")
    private List<List<Coordinate>> canvasEnclosures;
}
