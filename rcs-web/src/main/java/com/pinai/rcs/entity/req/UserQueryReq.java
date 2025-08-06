package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractPageQueryRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户查询请求
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
@ApiModel("用户列表查询")
public class UserQueryReq extends AbstractPageQueryRestRequest {

    @ApiModelProperty("用户名")
    private String userName;

    @ApiModelProperty("姓名")
    private String nickName;
}
