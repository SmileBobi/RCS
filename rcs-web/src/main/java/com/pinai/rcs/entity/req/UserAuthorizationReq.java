package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 登录请求
 *
 * @author pinai
 * @date 2021/11/29
 */
@Data
@ApiModel(description = "用户角色授权")
public class UserAuthorizationReq extends AbstractRestRequest {

    @ApiModelProperty(value = "用户ID或角色ID", required = true)
    @NotNull
    @NotBlank
    private String resourceId;

    @ApiModelProperty(value = "角色编号集合", required = true)
    @NotEmpty
    private List<String> ids;
}
