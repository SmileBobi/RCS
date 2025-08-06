package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.entity.db.PointDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel(value = "选中单元格查询单元格信息")
@AllArgsConstructor
public class GetCheckCellResp extends AbstractRestRequest {

    @ApiModelProperty(value = "点信息")
    @NotNull
    private List<pointInfoReq> pointInfoReqs;

    @ApiModelProperty(value = "单元格信息")
    @NotNull
    private List<PointDO> pointDOList;
}
