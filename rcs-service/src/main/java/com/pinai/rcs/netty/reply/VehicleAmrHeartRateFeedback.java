package com.pinai.rcs.netty.reply;

import lombok.Data;

/**
 * 车辆amr心率反馈
 *
 * @author pinai
 * @date 2021/09/27
 */
@Data
public class VehicleAmrHeartRateFeedback {

    private String amrId;

    /**
     * 机器人状态
     */
    private byte robotState;

    /**
     * 当前坐标 x
     */
    private int x;
    /**
     * 当前坐标 y
     */
    private int y;

    /**
     * 车头朝向(0 - ±18000，y 轴正方向为正数)
     */
    private Integer theta;

    /**
     * 速度
     */
    private String speed;

    /**
     * 错误信息
     */
    private String errorCode;

    /**
     * 电量
     */
    private String batteryLevel;

    /**
     * 电池电压
     */
    private Integer powerPressure;

    /**
     * 电流
     */
    private Integer electricCurrent;

    /**
     * 温度
     */
    private Integer temperature;

    /**
     * 心跳数
     */
    private Integer heartbeatCount;
}
