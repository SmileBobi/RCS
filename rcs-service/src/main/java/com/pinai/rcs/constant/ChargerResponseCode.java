package com.pinai.rcs.constant;

import com.pinai.rcs.common.constant.ResponseCode;

public enum ChargerResponseCode implements ResponseCode {
    CHARGER_NOT_EXIST("%s充电桩不存在", 1),
    CHARGER_POINT_NOT_EXIST("%s充电点不存在", 1),
    CHARGER_IS_NOT_ENABLED("当前充电桩不是【未启用】状态,不能修改", 0),
    CHARGER_STATE_NOT_ALLOWED_CHANGE("当前充电桩状态 [ %s ],不能修改", 1),
    CHARGER_UPDATE_ERROR("人工不能手动修改【充电中】【工作中】", 0),
    CHARGER_QR_CORE_EXISTED("%s二维码已存在充电桩", 1),
    CHARGER_CHARGE_STATUS("充电桩编号:%s,变更为%s 异常", 2),
    POINT_NOT_CHARGER_POINT("%s不是一个充电点", 1),
    POINT_EXISTED("%s点已存在充电桩", 1),
    QUEUE_BIND_ERROR("充电队列%s绑定异常", 1),
    QUEUE_REMOVE_ERROR("充电队列%移除异常", 1),
    QUEUE_INFO_IS_NULL("%s充电队列为null", 1),
    QUEUE_STATE_NO_START("%s任务的状态不是【充电中】", 1),
    QUEUE_STATE_IS_NOT_WAIT("%s任务的状态不是【待充电】", 1),
    QUEUE_STATE_IS_TOP("%s任务的状态已经置顶", 1),
    CHARGING_TASK_SEND_ERROR("车辆%s发送充电任务错误", 1),
    CHARGING_TASK_SEND__CHECK_ERROR("车辆%s发送充电任务错误", 1),
    ;

    private int initCode = 0;
    private String prefix = "10";

    ChargerResponseCode(String message, int args) {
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
