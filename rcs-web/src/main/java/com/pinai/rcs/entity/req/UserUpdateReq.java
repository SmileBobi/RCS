package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.utils.ParamUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 用户要求的
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
@ApiModel(description = "用户信息")
public class UserUpdateReq extends BaseUserReq {

    @ApiModelProperty(value = "用户编号", required = true)
    @NotNull
    @NotBlank
    private String userId;

    @ApiModelProperty(value = "密码", required = false)
    private String password;

    @Override
    public void checkInput() {
        super.checkInput();
        ParamUtil.notNullCheckLength(5, 16, this.password, "密码必须在5-16位");
    }
}
