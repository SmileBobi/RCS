package com.pinai.rcs.constant;

import com.pinai.rcs.common.constant.ResponseCode;

public enum TaskResponseCode implements ResponseCode {
    VEHICLEL_NON_NULL("创建任务失败，车辆ID不能为空", 0),
    VEHICLE_NOT_EXIST("创建任务失败，车辆%s不存在", 1),
    VEHICLE_NON_IDLE("创建单车移动任务失败，车辆非空闲状态", 0),
    CREATE_TASK_MAP_ID_NON_NULL("创建任务失败，地图ID不能为空", 0),
    CREATE_TASK_DESTINATION_NON_NULL("创建任务失败，目的地不能为空", 0),
    CREATE_TASK_DEVICE_TYPE_NON_NULL("创建任务失败，设备类型不能为空", 0),
    CREATE_TASK_VEHICLE_NON_CHARGE("创建停止充电任务失败，车辆状态非充电中", 0),
    TASK_NOT_EXISTS("任务%s不存在", 1),
    CHARGE_TASK_PAUSE_FAILED("充电任务不能取消", 0),
    TASK_PAUSED("任务%s已暂停", 1),
    TASK_CANCELED("任务%s已取消", 1),
    TASK_ERROR("任务%s状态异常", 1),
    TASK_COMPLETE("任务%s已经完成", 1),
    IDLE_TASK_PAUSE_FAILED("待处理任务不能暂停", 0),
    PAUSE_VEHICLE_FAIL("暂停车辆失败", 0),
    UNPAUSED_TASK_RECOVERY_FAILED("任务非暂停状态，恢复失败", 0),
    RECOVERY_VEHICLE_FAIL("恢复车辆失败", 0),
    TASK_VEHICLE_NOT_EXISTS("没有车辆执行当前任务", 0),
    CANCEL_TASK_FAILURE("取消任务失败", 0),
    CANCEL_TASK_NOT_ALLOWED("取消任务失败，当前状态禁止取消", 0),
    TASK_NON_PENDING("任务非待处理状态", 0),
    ASSIGN_TASK_TO_VEHICLE_FAILED("分配任务到车辆失败", 0),
    STOP_CHARGE_TASK_PAUSE_FAILED("停止充电任务不能取消", 0),
    POINT_NOT_EXISTS("点 %s 不存在", 1)
    ;

    private int initCode = 0;
    private String prefix = "10";

    TaskResponseCode(String message, int args) {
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
