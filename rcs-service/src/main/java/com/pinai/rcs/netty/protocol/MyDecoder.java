package com.pinai.rcs.netty.protocol;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.parser.Feature;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static io.netty.buffer.ByteBufUtil.appendPrettyHexDump;
import static io.netty.util.internal.StringUtil.NEWLINE;

/**
 * 我的解码器
 *
 * @author pinai
 * @date 2022/02/18
 */
@Slf4j
public class MyDecoder extends ByteToMessageDecoder {
    /**
     * 数据包基础长度
     */
    private final int BASE_LENGTH = 4;

    private static final byte HEAD = 0x23;

    private static final byte END = 0x3b;

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf in, List<Object> out) throws Exception {
        int length = in.readableBytes();

        //打印收到的数据
        //创建目标大小的数组
//        byte[] barray = new byte[in.readableBytes()];
//        System.out.println("数组大小"+barray.length);
//        //把数据从bytebuf转移到byte[]
//        in.getBytes(0,barray);
//        //将byte[]转成字符串用于打印
//        String str=new String(barray);
//        if (str.length()>0)
//        {
//            System.out.println(str);
//            System.out.flush();
//        }

        //基础长度不足，我们设定基础长度为4
        if (length < BASE_LENGTH) {
            return;
        }

        //记录包头位置
        int beginIdx;

        while (true) {
            // 获取包头开始的index
            beginIdx = in.readerIndex();
            // 标记包头开始的index
            in.markReaderIndex();
            // 读到了协议的开始标志，结束while循环
            if (in.readByte() == HEAD) {
                break;
            }
            // 未读到包头，略过一个字节、每次略过，一个字节，去读取，包头信息的开始标记
            in.resetReaderIndex();
            in.readByte();
            // 当略过，一个字节之后，数据包的长度，又变得不满足， 此时，应该结束。等待后面的数据到达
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
        int msgLength = in.readInt();
        //剩余长度不足可读取数量[没有结尾标识]
        readableCount = in.readableBytes();
        if (readableCount < msgLength + 1) {
            in.readerIndex(beginIdx);
            return;
        }

        byte[] data = new byte[msgLength];
        ByteBuf byteBuf = in.readBytes(data);
        //如果没有结尾标识，还原指针位置[其他标识结尾]
        byte end = in.readByte();
        if (end != END) {
            log(byteBuf);
            log.info("end error: msgLength: [{}],end: [{}] ", msgLength, end);
            log(byteBuf);
            in.readerIndex(beginIdx);
            byteBuf.release();
            return;
        }
//        byteBuf.release();
        VehicleMsgBean message = JSON.parseObject(data, VehicleMsgBean.class, new Feature[0]);
        //log.info("小车信息："+message.toString());
        out.add(message);
    }

    private static void log(ByteBuf buffer) {
        int length = buffer.readableBytes();
        int rows = length / 16 + (length % 15 == 0 ? 0 : 1) + 4;
        StringBuilder buf = new StringBuilder(rows * 80 * 2)
                .append("read index:").append(buffer.readerIndex())
                .append(" write index:").append(buffer.writerIndex())
                .append(" capacity:").append(buffer.capacity())
                .append(NEWLINE);
        appendPrettyHexDump(buf, buffer);
        log.info("byteBuf-log:{}", buf.toString());
    }

//    public static void main(String[] args) {
//        ByteBuf buffer = ByteBufAllocator.DEFAULT.buffer();
//        buffer.writeBytes(new byte[]{00, 00, 02, 0x2e});
//        int length = buffer.readInt();
//        System.out.println(length);
//    }
}
