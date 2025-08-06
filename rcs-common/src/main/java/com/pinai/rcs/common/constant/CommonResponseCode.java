package com.pinai.rcs.common.constant;

/**
 * 返回编码
 *
 * @author linpl
 */
public enum CommonResponseCode implements ResponseCode {
    /**
     * 通用异常编码
     */
    SUCCESS("99990000", "操作成功", 0),
    SERVER_ERROR("99990001", "服务器错误", 0),
    ILLEGAL_ARGUMENT("99990002", "参数错误：%s", 1),
    NO_PERMISSION("99990003", "无权限", 0),
    NOT_LOGIN("99990004", "用户未登录", 0),

    TOKEN_ERROR("99990005", "token异常", 1),
    USER_NO_ROLE_LOCKED_ERROR("99990006", "用户无角色锁定错误", 1),
    USER_NO_PERMISSION_LOCKED_ERROR("99990007", "用户无权限锁定错误", 1),

    NOT_FOUND("99990011", "数据不存在", 0),
    ALREADY_EXISTS("99990012", "数据已存在", 0),

    DB_FAILURE("99990031", "数据库异常", 0),

    LOCK_FAILURE("999990041", "获取锁失败", 0);

    private String code;
    private String message;
    private int args;

    private CommonResponseCode(String code, String message, int args) {
        this.code = code;
        this.message = message;
        this.args = args;
    }


    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public int getArgs() {
        return args;
    }
}
