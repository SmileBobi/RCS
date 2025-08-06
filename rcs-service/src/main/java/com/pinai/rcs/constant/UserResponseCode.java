package com.pinai.rcs.constant;

import com.pinai.rcs.common.constant.ResponseCode;

/**
 * 用户响应代码
 *
 * @author pinai
 * @date 2021/12/07
 */
public enum UserResponseCode implements ResponseCode {
    USER_INFO_IS_NULL("用户%s不存在！", 1),
    USER_NAME_EXIST("用户名%s已经存在！", 1),
    ACCOUNT_DISABLE("用户%s是禁用状态！", 1),
    USER_PASSWORD_ERROR("用户名或者密码错误！", 0),
    ROLE_IS_NULL("用户 %s 没有角色", 1),
    AUTHORIZATION_DELETE_ROLE_ERROR("用户%s授权角色时、移除之前绑定关系失败！", 1),
    AUTHORIZATION_BIND_ROLE_ERROR("用户%s授权角色%s时、绑定失败！", 2),
    AUTHORIZATION_DELETE_PERMISSION_ERROR("角色%s授权资源时、解除绑定失败！", 1),
    AUTHORIZATION_BIND_PERMISSION_ERROR("角色%s授权资源%s时、绑定失败！", 2),
    ;

    private int initCode = 0;
    private String prefix = "10";

    UserResponseCode(String message, int args) {
        this.code = formatCode(prefix, initCode++);
        this.message = message;
        this.args = args;
    }

    private String code;
    private String message;
    private int args;

    @Override
    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getArgs() {
        return args;
    }
}
