package com.pinai.rcs.common.page;

import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;

@Data
@ApiModel(description = "分页查询货架信息")
public class ShelfPageQuery extends AbstractPageQueryRestRequest {
    @ApiModelProperty(value = "货架编号", required = false)
    private String shelfCode;

    @ApiModelProperty(value = "货架类型", required = false)
    private String type;

    @ApiModelProperty(value = "货架状态", required = false)
    private String state;

    @ApiModelProperty(value = "启用状态", required = false)
    private String enabled;

    @ApiModelProperty(value = "创建开始时间", required = false)
    private Date dateStart;

    @ApiModelProperty(value = "创建结束时间", required = false)
    private Date dateEnd;
}
