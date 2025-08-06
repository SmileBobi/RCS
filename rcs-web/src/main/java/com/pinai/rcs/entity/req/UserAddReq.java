package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.*;

/**
 * 用户要求的
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
@ApiModel(description = "用户信息")
public class UserAddReq extends BaseUserReq {

    @ApiModelProperty(value = "密码", required = true)
    @NotNull
    @NotBlank
    @Length(min = 5, max = 16)
    private String password;
}
