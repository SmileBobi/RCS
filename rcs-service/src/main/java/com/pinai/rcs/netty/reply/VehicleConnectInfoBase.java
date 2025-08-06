package com.pinai.rcs.netty.reply;

import io.netty.channel.Channel;
import lombok.Data;

/**
 * 车辆连接信息基础
 *
 * @author pinai
 * @date 2021/10/13
 */
@Data
public class VehicleConnectInfoBase {
    /**
     * 消息主键
     */
    private String vehicleId;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 连接channel
     */
    private Channel channel;
}
