package com.pinai.rcs.entity.dto;

import lombok.Data;

@Data
public class RealTimeVehicleDto {
    /**
     * 小车ID
     */
    private String id;

    /**
     * 小车位置点 ID
     */
    private Integer pointId;

    /**
     * 当前小车绑定的货架二维码
     */
    private String shelfQrcode;

    /**
     * 小车角度
     */
    private Integer angle;

    /**
     * 小车x坐标(px)
     */
    private Integer x;

    /**
     * 小车y坐标(px)
     */
    private Integer y;

    /**
     * 矩形的长度（X轴）
     */
    private Integer length;

    /**
     * 矩形的宽度（y轴）
     */
    private Integer width;

    /**
     * 车辆状态： 空闲、执行中、暂停中、异常、充电中
     */
    private String state;

    /**
     * 小车实时电量
     */
    private String energyLevel;

    /**
     * 小车主任务
     */
    private String taskId;

    /**
     * 小车子任务
     */
    private String subTaskId;

    /**
     * 主任务状态
     */
    private String taskState;
}
