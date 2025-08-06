package com.pinai.rcs.common.api.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "分页查询基类")
public abstract class AbstractPageQueryRestRequest extends AbstractRestRequest {

    @ApiModelProperty(value = "分页方式", required = true)
    private Page page;

    @Override
    public void checkInput() {
        super.checkInput();
    }
}
