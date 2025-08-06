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
@ApiModel("角色列表查询")
public class RoleQueryReq extends AbstractPageQueryRestRequest {

    @ApiModelProperty("角色状态")
    private String status;

    @ApiModelProperty("角色名称")
    private String roleName;
}
