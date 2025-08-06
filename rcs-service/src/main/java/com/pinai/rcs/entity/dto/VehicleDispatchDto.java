package com.pinai.rcs.entity.dto;

import lombok.Data;

/**
 * 车辆调度dto
 *
 * @author pinai
 * @date 2021/11/23
 */
@Data
public class VehicleDispatchDto {

    private String vehicleId;

    private String state;

    private String enableState;

    private String deviceType;

    /**
     * 小车实时电量
     */
    private String energyLevel;


    /**
     * 小车角度
     */
    private Integer angle;

    /**
     * 托盘高度
     */
    private Integer podHeight;

    private String shelfQrcode;

    /**
     * 速度
     */
    private String velocity;

    /**
     * 当前状态
     */
    private String currentState;

    /**
     * 车辆状态： 0：空闲、1：已接受到 route 指令，准备移动  2：执行任务中，执行移动，举起放下货架，校验，旋转相关命令为此状态、 3：充电中 4：异常  5：暂停中
     */
    private String robotState;

    /**
     * 小车x坐标
     */
    private Integer x;

    /**
     * 小车y坐标
     */
    private Integer y;

}
