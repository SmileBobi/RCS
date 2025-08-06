package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "任务接收请求参数")
public class AgvTaskReceiveReq extends BaseTaskReceiveReq {

    @ApiModelProperty(value = "货架编号")
    @NotBlank(message = "货架编号不能为空")
    private String shelfId;

    @ApiModelProperty(value = "搬运类型")
    private String transferType;

    @ApiModelProperty(value = "目的地点")
    private Integer destination;

    @Override
    public void checkInput() {
        super.checkInput();

    }
}
