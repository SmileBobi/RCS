package com.pinai.rcs.netty.protocol;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 自主移动小车译码器
 *
 * @author pinai
 * @date 2022/02/18
 */
@Slf4j
public class NettyAgvDecoder extends ByteToMessageDecoder {
    /**
     * 数据包基础长度
     */
    private static final int BASE_LENGTH = 4;

    private static final byte HEAD = 0x23;

    private static final byte END = 0x3b;

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf in, List<Object> out) throws Exception {
        //基础长度不足，我们设定基础长度为4
        if (in.readableBytes() < BASE_LENGTH) {
            return;
        }
        int beginIdx; //记录包头位置

        while (true) {
            // 获取包头开始的index
            beginIdx = in.readerIndex();
            // 标记包头开始的index
            in.markReaderIndex();
            // 读到了协议的开始标志，结束while循环
            byte head = in.readByte();
            if (head == HEAD) {
                break;
            }
            // 未读到包头，略过一个字节
            // 每次略过，一个字节，去读取，包头信息的开始标记
            in.resetReaderIndex();
            in.readByte();
            // 当略过，一个字节之后，
            // 数据包的长度，又变得不满足
            // 此时，应该结束。等待后面的数据到达
            if (in.readableBytes() < BASE_LENGTH) {
                return;
            }
        }

        //剩余长度不足可读取数量[没有内容长度位]
        int readableCount = in.readableBytes();
        if (readableCount <= 1) {
            in.readerIndex(beginIdx);
            return;
        }

        //长度域占4字节，读取int
        byte[] contentLength = new byte[4];
        in.readBytes(contentLength);
        int msgLength = byteArrayToInt(contentLength);

        //剩余可读长度不足可读取数量[没有结尾标识] [msgLength + 1]是加上结束标识 这个字节
        readableCount = in.readableBytes();
        if (readableCount < msgLength + 1) {
            in.readerIndex(beginIdx);
            return;
        }

        ByteBuf msgContent = in.readBytes(msgLength);

        //如果没有结尾标识，还原指针位置[其他标识结尾]
        byte end = in.readByte();
        if (end != END) {
            in.readerIndex(beginIdx);
            msgContent.release();
            return;
        }
        byte[] data = new byte[msgContent.readableBytes()];
        msgContent.readBytes(data);
        msgContent.release();
        VehicleMsgBean message = JSON.parseObject(data, VehicleMsgBean.class, new Feature[0]);
        out.add(message);
    }

    public static int byteArrayToInt(byte[] b) {
        int res = 0;
        for (int i = 0; i < b.length; i++) {
            res += (b[i] & 0xff) << ((3 - i) * 8);
        }
        return res;
    }
}
