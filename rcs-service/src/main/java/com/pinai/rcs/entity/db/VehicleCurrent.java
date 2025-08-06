package com.pinai.rcs.entity.db;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@TableName("t_vehicle_current")
@EqualsAndHashCode(callSuper = false)
public class VehicleCurrent {

    /**
     * 小车ID
     */
    @TableId
    private String vehicleId;

    /**
     * 小车位置点 ID
     */
    private Integer pointId;

    /**
     * 当前小车绑定的货架ID
     */
    private String shelfId;

    /**
     * 车辆IP
     */
    private String vehicleIp;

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
     * 主控配置文件版本
     */
    private String paramConfigVersion;

    /**
     * 上位机版本
     */
    private String upSystemVersion;

    /**
     * 最大负重
     */
    private Integer maxFreeWeight;

    /**
     * 小车实时电量
     */
    private String energyLevel;

    /**
     * 设备类型【1-AGV；2-AMR】
     */
    private String deviceType;
    /**
     * 小车角度
     */
    private Integer angle;

    /**
     * 托盘高度
     */
    private Integer podHeight;

    /**
     * 速度
     */
    private String velocity;

    /**
     * 小车状态
     */
    private String state;

    /**
     * 任务状态
     */
    private String taskState;

    /**
     * 车辆状态： 0：空闲、1：已接受到 route 指令，准备移动  2：执行任务中，执行移动，举起放下货架，校验，旋转相关命令为此状态、 3：充电中 4：异常  5：暂停中
     */
    private String robotState;

    /**
     * 货架二维码
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String shelfQrcode;

    /**
     * 错误编码
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String errorCode;

    /**
     * 错误代码的时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String errorCodeTime;

    /**
     * 状态异常分类，
     * 0：无异常，
     * 1：心跳异常，
     * 2：errorcode超时异常
     * 3 robotstatec超时异常
     * 4:连续发送任务异常
     * 5:agv当前位置錯誤
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer errorState;

    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String stateErrorTime;

    /**
     * 补发次数
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer workAroundNum;

    /**
     * 最后一次心跳时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String finallyHeartbeatTime;

    /**
     * 小车x坐标
     */
    private Integer x;

    /**
     * 小车y坐标
     */
    private Integer y;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;

    /**
     * 心跳数
     */
    private Integer heartbeatCount;
}
