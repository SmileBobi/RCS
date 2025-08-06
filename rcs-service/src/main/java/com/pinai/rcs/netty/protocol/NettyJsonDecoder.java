package com.pinai.rcs.netty.protocol;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class NettyJsonDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        byte[] data = new byte[in.readableBytes()];
        //log.info("byte length: [{}]", data.length);
        in.readBytes(data);
        VehicleMsgBean message = (VehicleMsgBean) JSON.parseObject(data, VehicleMsgBean.class, new Feature[0]);
        out.add(message);
    }
}
