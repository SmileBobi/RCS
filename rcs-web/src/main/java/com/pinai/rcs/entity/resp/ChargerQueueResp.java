package com.pinai.rcs.entity.resp;

import com.pinai.rcs.entity.db.ChargerQueue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("充电任务列表返回参数")
@Builder
public class ChargerQueueResp implements Serializable {

    @ApiModelProperty("充电任务列表")
    private List<ChargerQueue> list;

    @ApiModelProperty("充电任务总数")
    private Long sum;

    @ApiModelProperty("优先级高的任务数量")
    private int tallPriority;

    @ApiModelProperty("优先级低的任务数量")
    private int lowPriority;
}
