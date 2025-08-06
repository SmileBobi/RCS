package com.pinai.rcs.common.api.req;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(description = "REST接口请求基类")
public abstract class AbstractRestRequest implements Serializable {

    public void checkInput() {

    }

}
