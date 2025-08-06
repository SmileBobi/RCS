package com.pinai.rcs.netty.protocol;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NettyJsonEncoder extends MessageToByteEncoder<VehicleMsgBean> {
    @Override
    protected void encode(ChannelHandlerContext ctx, VehicleMsgBean msg, ByteBuf out) throws Exception {
        //JSONObject object = JSONUtil.parseObj(msg);
        //byte[] bytes = object.toString().getBytes();
        byte[] bytes = JSON.toJSONBytes(msg, new SerializerFeature[0]);
        //log.info("encoder->  msg:   |  bytes:", msg, bytes.length);
        //byte[] data = JSON.toJSONBytes(msg, new SerializerFeature[0]);
        //log.info("NET_OUT|chnlId=[{}]|msg=[{}]|size=[{}bytes]", new Object[]{ctx.channel().id().asShortText(), object, bytes.length});
        out.writeBytes(bytes);
    }
}
