package com.pinai.rcs.entity.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.Set;

/**
 * 基本用户信息请求
 *
 * @author pinai
 * @date 2021/12/02
 */
@Data
public class BaseUserInfoResp {

    @ApiModelProperty(value = "用户id")
    private String userId;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "用户昵称")
    private String nickName;

    @ApiModelProperty(value = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "手机号码")
    private String mobile;

    @ApiModelProperty(value = "职位")
    private String position;

    @ApiModelProperty(value = "性别（0、男；1、女）")
    private String sex;

    @ApiModelProperty(value = "头像")
    private String icon;

    @ApiModelProperty(value = "帐号状态（0、正常；1、禁用）")
    private String status;
}
