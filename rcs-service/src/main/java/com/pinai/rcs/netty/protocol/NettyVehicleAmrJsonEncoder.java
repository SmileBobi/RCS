package com.pinai.rcs.netty.protocol;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.pinai.rcs.netty.reply.VehicleArmMsgBean;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NettyVehicleAmrJsonEncoder extends MessageToByteEncoder<VehicleArmMsgBean> {
    @Override
    protected void encode(ChannelHandlerContext ctx, VehicleArmMsgBean msg, ByteBuf out) throws Exception {
        byte[] bytes = JSON.toJSONBytes(msg, new SerializerFeature[0]);
        out.writeBytes(bytes);
    }
}
