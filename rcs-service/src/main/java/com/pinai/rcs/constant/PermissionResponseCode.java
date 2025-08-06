package com.pinai.rcs.constant;

import com.pinai.rcs.common.constant.ResponseCode;

/**
 * 用户响应代码
 *
 * @author pinai
 * @date 2021/12/07
 */
public enum PermissionResponseCode implements ResponseCode {
    EXIST_NODE("资源%s存在子节点、不允许删除！", 1),
    PARENT_NODE_DIRECTORY_MODIFICATION_IS_NOT_ALLOWED("父节点不允许修改上级目录！", 1),
    ;

    private int initCode = 0;

    private String prefix = "11";

    PermissionResponseCode(String message, int args) {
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
