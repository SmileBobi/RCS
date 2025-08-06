package com.pinai.rcs.entity.resp;

import com.pinai.rcs.common.api.resp.PageResult;
import com.pinai.rcs.entity.db.AmrMap;
import com.pinai.rcs.entity.db.WarehouseMap;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "地图管理页面初始化返参")
public class AMRMapQueryResp {

    @ApiModelProperty(value = "运行中的地图（状态为启用）")
    private Integer enableNum;

    @ApiModelProperty(value = "查询非运行中的地图（状态为未启用）")
    private Integer disableNum;

    @ApiModelProperty(value = "地图列表")
    private PageResult<AmrMap> mapPageResult;
}
