package com.pinai.rcs.constant;

import com.pinai.rcs.common.constant.ResponseCode;

public enum VehicleResponseCode implements ResponseCode {
    VEHICLE_NOT_EXIST("车辆%s不存在", 1),
    VEHICLE_ID_IS_NULL("车辆编号为空", 0),
    VEHICLE_TASK_PARAM_ERROR("指令[%s]参数异常", 1),
    VEHICLE_PREMISE_TASK_IS_NULL("指令[%s]前提任务为空", 1),
    VEHICLE_OPERATION_IS_NULL("指令码类型为空", 0),
    VEHICLE_INSTRUCTION_NOT_YET_PROCESSED("指令%s尚未处理", 1),
    VEHICLE_CURRENT_TASK_SAME_COORDINATES("车辆%s当前坐:%s,%s和发送的坐标相同", 3),
    VEHICLE_ID_QUERY_ERROR("车辆最大编号查询失败", 0),
    VEHICLE_IS_NOT_START("车辆%s不是启用状态", 1),
    VEHICLE_CURRENT_NOT_EXIST("车辆%s实时信息不存在", 1),
    VEHICLE_INFO_NOT_EXIST("车辆%s实时信息或车辆信息不存在", 1),
    VEHICLE_ENABLE_STATE("车辆启用状态、不能进行修改、删除操作", 0),
    VEHICLE_POINT_NOT_EXIST("车辆%s点信息不存在", 1),
    VEHICLE_SHELF_NOT_EXIST("车辆%s当前点货架不存在", 1),
    VEHICLE_NOT_LIFTED("车辆%s当前并未顶升货架", 1),
    VEHICLE_SHELF_NOT_STORAGE_AREAS("车辆%s放下的货架位置不是存储区", 1),
    VEHICLE_NOT_CHARGED_STATE("车辆%s不是待充电的状态", 1),
    VEHICLE_STATE_IS_NOT_WAING_OR_IDLE("车辆不是待充电或者空闲状态", 0),
    VEHICLE_NOT_IDLE_STATE("车辆%s不是空闲的状态", 1),
    VEHICLE_CHARGE_TASK_EXISTED("车辆%s充电任务已存在", 1),
    VEHICLE_STATE_NOT_CHARGING("车辆%s不是充电状态", 1),
    VEHICLE_CHARGE_TASK_QUEUE_ERROR("创建充电任务队列失败", 0),
    VEHICLE_CHECK_CHARGING_SUCCESS("success", 0),
    VEHICLE_ERROR_TYPE_REPEAT("小车异常类型重复", 0),
    VEHICLE_ERROR_CODE_QUERY_ERROR("车辆最大异常编号查询失败", 0),
    VEHICLE_ERROR_SAVE_FAIL("车辆异常数据保存失败", 0),
    VEHICLE_ERROR_UPDATE_FAIL("车辆异常数据修改失败", 0),
    VEHICLE_ERROR_CLOSE_FAIL("车辆异常数据关闭失败", 0),
    ;

    private int initCode = 0;
    private String prefix = "10";

    VehicleResponseCode(String message, int args) {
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
