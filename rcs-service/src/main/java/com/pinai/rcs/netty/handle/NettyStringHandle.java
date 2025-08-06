package com.pinai.rcs.netty.handle;

import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Slf4j
@Scope("prototype")
@Component
@ChannelHandler.Sharable
public class NettyStringHandle extends SimpleChannelInboundHandler<String> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
        log.info("client send data[{}]", msg);
        ctx.channel().writeAndFlush("server send info").addListener((ChannelFuture future) -> {
            if (future.isSuccess()) {
                log.info("send success!");
            }
        });
    }
}
