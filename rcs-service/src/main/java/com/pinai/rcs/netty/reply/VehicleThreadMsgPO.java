package com.pinai.rcs.netty.reply;

import lombok.Data;

/**
 * 小车所属线程id实体类
 *
 * @author pinai
 * @date 2021/06/25
 */
@Data
public class VehicleThreadMsgPO {
    /**
     * 小车id
     */
    private String id;
    /**
     * 线程id
     */
    private String threadId;
    /**
     * 是否执行
     */
    private boolean isExecute;
    /**
     * 是否存活
     */
    private boolean isLive;

    public VehicleThreadMsgPO() {
        this.isExecute = true;
        this.isLive = true;
    }
}
