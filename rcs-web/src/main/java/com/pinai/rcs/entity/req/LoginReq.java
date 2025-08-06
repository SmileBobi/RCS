package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 登录请求
 *
 * @author pinai
 * @date 2021/11/29
 */
@Data
@ApiModel(description = "登录请求")
public class LoginReq extends AbstractRestRequest {

    @ApiModelProperty(value = "用户名", required = true)
    @NotNull
    @NotBlank
    @Length(min = 2, max = 12)
    private String username;

    @ApiModelProperty(value = "密码", required = true)
    @NotNull
    @NotBlank
    @Length(min = 5, max = 16)
    private String password;
}
