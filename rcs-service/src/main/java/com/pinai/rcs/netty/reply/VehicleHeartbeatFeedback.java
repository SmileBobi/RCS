package com.pinai.rcs.netty.reply;

import lombok.Data;

import java.util.Date;

/**
 * AGV心跳反馈
 */
@Data
public class VehicleHeartbeatFeedback {
    /**
     * AGV 本机 ID
     */
    private String agvId;
    /**
     * 状态
     * 0 	空闲
     * 1 	AGV 已接受到 route 指令，准备移动。
     * 2 	AGV 执行任务中，执行移动，举起放下货架，校验，旋转相关命令为此状态。
     * 3 	AGV 执行充电命令，充电中。
     * 4 	异常
     * 5 	暂停状态。
     */
    private byte robotState;
    /**
     * 是否在二维码上方
     */
    private byte isOnCode;
    /**
     * 是否顶着货架 1-有货架
     */
    private byte bucketState;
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
    private int heading;
    /**
     * 前方是否有障碍物(默认 false，移动过程中有障碍物阻碍行动变为 true，恢复行动后变为 false)
     */
    private boolean isObstacle;
    /**
     * 托盘高度（单位：毫米）
     */
    private int podHeight;
    /**
     * 车辆速度（单位：毫米/秒）
     */
    private String speed;
    /**
     * 错误信息
     */
    private String errorCode;
    /**
     * 程序版本标记
     */
    private byte pragramVersionTag;
    /**
     * 主控版本
     */
    private String robotVersion;
    /**
     * 主控配置文件版本
     */
    private String paramConfigVersion;
    /**
     * DSP 版本
     */
    private String dspVersion;
    /**
     * 电池固件版本
     */
    private String battaryVersion;
    /**
     * FPGA 固件版本
     */
    private String fpgaVersion;
    /**
     * CPLD 固件版本
     */
    private String cpldVersion;
    /**
     * 上位机版本
     */
    private String upSystemVersion;
    /**
     * 电量（百分比，保留三位有效数）
     */
    private String power;
    /**
     * 电量池压 /V
     */
    private int powerPressure;
    /**
     * 电流 /mA
     */
    private int electricCurrent;
    /**
     * 电池温度 /°C
     */
    private int temperature;
    /**
     * 校验标记（校验操作，返回此特殊帧）
     */
    private byte verifyTag;
    /**
     * 货架 ID
     */
    private String trayID;
    /**
     * 货架角度
     */
    private String trayHeading;
    /**
     * 里程有效标记
     */
    private byte mileageTag;
    /**
     * 总里程
     */
    private String allMileage;
    /**
     * 指令信息标记
     */
    private byte instructionTag;
    /**
     * 指令 id(对应操作指令中的 OperationId)
     */
    private String instructionId;
    /**
     * 指令类型（对应操作指令中的
     * OperationCode）
     */
    private String instructionCode;
    /**
     * 指令状态
     * RECEIVE 接收到，
     * EXECUTION：执行中，
     * COMPLETED：已完成，
     * EXCEPTION：异常
     * ）
     */
    private String instructionState;

    /**
     * 最后心跳的时间
     */
    private Date finallyHeartbeatTime;
}
