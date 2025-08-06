package com.pinai.rcs.entity.req;

import com.pinai.rcs.common.api.req.AbstractRestRequest;
import com.pinai.rcs.common.utils.ParamUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 角色要求
 *
 * @author pinai
 * @date 2021/12/01
 */
@Data
@ApiModel(description = "角色信息")
public class RoleReq extends AbstractRestRequest {

    @ApiModelProperty(value = "角色名称", required = true)
    @NotNull
    @NotBlank
    @Length(min = 2, max = 12)
    private String roleName;

    @ApiModelProperty(value = "角色key", required = true)
    @NotNull
    @NotBlank
    @Length(min = 5, max = 16)
    private String roleKey;

    @ApiModelProperty(value = "描述", required = true)
    private String description;

    @ApiModelProperty(value = "账号启用状态：0：启用 1：禁用", required = true)
    @NotNull
    @NotBlank
    private String status;

    @Override
    public void checkInput() {
        super.checkInput();
        ParamUtil.notNullCheckLength(6, 20, this.description, "描述必须在6-20位！");
    }
}
