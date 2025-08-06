package com.pinai.rcs.entity.dto;

import com.pinai.rcs.constant.ShelfOperationType;
import com.pinai.rcs.constant.ShelfStateEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class UpdateShelfInfo {

    @ApiModelProperty("货架二维码")
    private String shelfCode;

    @ApiModelProperty("操作类型(ShelfOperationType):delete 删除该货架,free 修改该货架为空闲,execute 修改该货架为执行中")
    private String type;
}
