package com.pinai.rcs.netty.protocol;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;

import java.nio.charset.StandardCharsets;

@Slf4j
public class MyEncoder extends MessageToByteEncoder<VehicleMsgBean> {

    @Override
    protected void encode(ChannelHandlerContext ctx, VehicleMsgBean in, ByteBuf out) throws Exception {
        try {
            String toJsonStr = JSONUtil.toJsonStr(in);
            String left = StrUtil.replace(toJsonStr, "\"{", "{");
            String right = StrUtil.replace(left, "}\"", "}");
            String data = StringEscapeUtils.unescapeJava(right);
            byte[] bytes = data.getBytes(StandardCharsets.UTF_8);
            out.writeByte(0x23);
            out.writeInt(bytes.length);
            out.writeBytes(bytes);
            out.writeByte(0x3b);
            //log.info("msgLeg：{},可读字节：{}", bytes.length, out.readableBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * int转byte数组，高字节序
     *
     * @param value
     * @return
     */
    public static byte[] intToBytes(int value) {
        byte[] src = new byte[4];
        src[3] = (byte) (value & 0xFF);
        src[2] = (byte) ((value >> 8) & 0xFF);
        src[1] = (byte) ((value >> 16) & 0xFF);
        src[0] = (byte) ((value >> 24) & 0xFF);
        return src;
    }
}
