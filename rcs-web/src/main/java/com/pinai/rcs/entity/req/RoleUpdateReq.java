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
public class RoleUpdateReq extends RoleReq {

    @ApiModelProperty(value = "角色编号", required = true)
    @NotNull
    @NotBlank
    private String roleId;
}
