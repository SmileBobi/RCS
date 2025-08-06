package com.pinai.rcs.netty.reply;

import lombok.Data;

/**
 * AGV初始化内容
 */
@Data
public class VehicleInitContent {
    /**
     * agvId
     */
    private String agvId;
    /**
     * RCS 服务器 IP 地址
     */
    private String host;
    /**
     * 端口
     */
    private int port;
    /**
     * 延迟标志
     */
    private boolean nodeLay;
    /**
     * 八位二维码坐标值
     */
    private String qrCode;
    /**
     * 延迟时间(单位默认为：秒)
     */
    private int timeout;
}
