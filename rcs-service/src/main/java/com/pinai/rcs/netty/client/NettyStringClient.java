package com.pinai.rcs.netty.client;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.pinai.rcs.common.api.req.Page;
import com.pinai.rcs.netty.protocol.NettyJsonDecoder;
import com.pinai.rcs.netty.protocol.NettyJsonEncoder;
import com.pinai.rcs.netty.reply.VehicleInitContent;
import com.pinai.rcs.netty.reply.VehicleMsgBean;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
public class NettyStringClient {
    public static void main(String[] args) throws InterruptedException {
            new Bootstrap()
                    .group(new NioEventLoopGroup())
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline ph = ch.pipeline();
                            ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(2147483647, 0, 4, 0, 4));
                            ch.pipeline().addLast(new StringDecoder());

                            ch.pipeline().addLast(new LengthFieldPrepender(4, false));
                            ch.pipeline().addLast(new StringEncoder());


                            ph.addLast(new IdleStateHandler(0, 4, 0, TimeUnit.SECONDS));
                            //业务逻辑实现类
                            ph.addLast(new ChannelInboundHandlerAdapter() {

                                /** 循环次数 */
                                private int count = 1;

                                @Override
                                public void channelActive(ChannelHandlerContext ctx) throws Exception {
                                    ctx.channel().writeAndFlush("hello netty").addListener((ChannelFuture future) -> {
                                        if (future.isSuccess()) {
                                            log.info("send success!");
                                        }
                                    });
                                }
                            });
                        }
                    })
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .connect("127.0.0.1", 8088) // 4
                    .sync();

    }
}
