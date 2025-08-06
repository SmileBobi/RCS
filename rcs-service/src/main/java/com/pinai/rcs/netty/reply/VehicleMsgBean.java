package com.pinai.rcs.netty.reply;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * AGV 通信主体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VehicleMsgBean implements Serializable {
    /**
     * 消息主键:使用标准的 uuid
     */
    private String id;
    /**
     * 消息类型:
     * INIT，初始化消息；
     * DATA，正常通讯消息；
     */
    private String msgType;
    /**
     * 枚举如下：
     * command:下发的指令处理路径；
     * operationResult:AGV 向上层汇报的指令反馈；
     * frame: AGV 向上层汇报的车体信息；
     */
    private String path;
    /**
     * 消息内容: Json 格式、同类型的消息和处理路径对应的 bean 不相同
     */
    private String content;
}
