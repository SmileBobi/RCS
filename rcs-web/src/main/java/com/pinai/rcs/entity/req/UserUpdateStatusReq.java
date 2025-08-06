package com.pinai.rcs.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 用户更新状态要求
 *
 * @author pinai
 * @date 2021/12/03
 */
@Data
@ApiModel(description = "修改用户状态")
public class UserUpdateStatusReq {

    @ApiModelProperty(value = "用户编号", required = true)
    @NotNull
    @NotBlank
    private String userId;

    @ApiModelProperty(value = "用户状态", required = true)
    @NotNull
    @NotBlank
    private String status;
}
