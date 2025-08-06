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
@ApiModel("权限列表查询")
public class PermissionQueryReq extends AbstractPageQueryRestRequest {

    @ApiModelProperty("权限路径")
    private String path;

    @ApiModelProperty("权限名称")
    private String name;
}
