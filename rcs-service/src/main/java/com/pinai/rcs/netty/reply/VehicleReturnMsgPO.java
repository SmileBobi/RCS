package com.pinai.rcs.netty.reply;

import io.netty.channel.Channel;
import lombok.Data;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 车辆返回味精阿宝
 *
 * @author pinai
 * @date 2021/11/26
 */
@Data
public class VehicleReturnMsgPO {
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

    /**
     * 指令补发计数
     */
    private int reissueCount;

    /**
     * 更换数
     */
    private AtomicInteger replacementCount = new AtomicInteger(0);

    /**
     * 最后重新发行时间
     */
    private Date lastReissueTime;

    public int increase() {
        return this.replacementCount.getAndIncrement();
    }

    public void clearCount() {
        this.replacementCount.set(0);
    }

}
