package com.pinai.rcs.netty.reply;

import lombok.Data;

import java.util.List;

/**
 * AGV指令反馈
 */
@Data
public class VehicleOperationFeedback {
    /**
     * AGV 本机 ID
     */
    private String agvId;

    /**
     * 动作指令
     */
    private String operationCode;

    /**
     * 动作指令 ID
     */
    private String operationId;

    /**
     * 朝向(AGV 或者货架旋转后的朝向)
     */
    private int direction;

    /**
     * 目标位置坐标 X（安全移动的 x 坐标）
     */
    private int x;
    /**
     * 目标位置坐标 Y（安全移动的 y 坐标）
     */
    private int y;
    /**
     * 路径点的集合（起始点-转弯点（多个）-终
     * 点）,( coordinate 为包含 xy 坐标的实体，x，
     * y 为 int 类型)
     */
    private List<Coordinate> steps;

    /**
     * 充电口方向
     */
    private int evChargeDirection;

    /**
     * 托盘高度
     */
    private int podHeight;
    /**
     * 货架二维码
     */
    private String qrCode;
    /**
     * 执行结果
     */
    private String result;
}
