package com.pinai.rcs.netty.client;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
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
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
public class NettyClient {
    public static void main(String[] args) throws InterruptedException {
        new Bootstrap()
                .group(new NioEventLoopGroup())
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ChannelPipeline ph = ch.pipeline();
                        ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(2147483647, 0, 4, 0, 4));
                        ch.pipeline().addLast(new NettyJsonDecoder());
                        ch.pipeline().addLast(new LengthFieldPrepender(4, false));
                        ch.pipeline().addLast(new NettyJsonEncoder());
                        ph.addLast(new IdleStateHandler(30, 10, 10, TimeUnit.SECONDS));
                        //业务逻辑实现类
                        ph.addLast(new ChannelInboundHandlerAdapter() {

                            /** 循环次数 */
                            private int count = 1;

                            @Override
                            public void channelActive(ChannelHandlerContext ctx) throws Exception {
                                String ip = ctx.channel().remoteAddress().toString().split(":")[0].split("\\/")[1];
                                String port = ctx.channel().remoteAddress().toString().split(":")[1];
                                int post = Integer.parseInt(port);

                                VehicleMsgBean bean = new VehicleMsgBean();
                                bean.setId(IdUtil.simpleUUID());
                                bean.setPath(null);
                                bean.setMsgType("INIT");

                                VehicleInitContent content = new VehicleInitContent();
                                content.setAgvId(IdUtil.simpleUUID());
                                content.setHost(ip);
                                content.setQrCode("qrcode");
                                content.setPort(post);
                                content.setNodeLay(true);
                                content.setTimeout(111);

                                bean.setContent(JSONObject.toJSONString(content));
                                ctx.channel().writeAndFlush(bean).addListener((ChannelFuture future) -> {
                                    log.info("建立连接时 send info：{}", bean.toString());
                                });
                            }

                            /**
                             * 业务逻辑处理
                             */
                            @Override
                            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                                log.info("接收到 server info：{}", JSONObject.toJSONString((VehicleMsgBean) msg));
                            }

                            /**
                             * 心跳请求处理 每4秒发送一次心跳请求;
                             *
                             */
                            @Override
                            public void userEventTriggered(ChannelHandlerContext ctx, Object obj) throws Exception {
                                if (obj instanceof IdleStateEvent) {
                                    IdleStateEvent event = (IdleStateEvent) obj;
                                    if (IdleState.WRITER_IDLE.equals(event.state())) { // 如果写通道处于空闲状态,就发送心跳命令
                                        VehicleMsgBean bean = new VehicleMsgBean();

                                    }
                                }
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
