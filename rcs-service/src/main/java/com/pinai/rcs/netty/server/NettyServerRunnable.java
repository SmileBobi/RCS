package com.pinai.rcs.netty.server;

import com.pinai.rcs.netty.handle.NettyStringHandle;
import com.pinai.rcs.netty.protocol.*;
import com.pinai.rcs.netty.handle.NettyAgvServerHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.TooLongFrameException;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class NettyServerRunnable implements Runnable {

    @Autowired
    private NettyAgvServerHandler nettyAgvServerHandler;

    @Autowired
    private NettyStringHandle stringHandle;

    @Value("${rcs.simulate}")
    private boolean simulate;

    /**
     * 启动 RCS Netty server
     */
    public void start() {
        //配置服务端的NIO线程组：实际上EventLoopGroup就是Reactor线程组、两个Reactor一个用于服务端接收客户端的连接，另一个用于进行SocketChannel的网络读写
        EventLoopGroup bossGroup = new NioEventLoopGroup();
        EventLoopGroup workerGroup = new NioEventLoopGroup();
        try {
            //ServerBootstrap对象是Netty用于启动NIO服务端的辅助启动类，目的是降低服务端开发的复杂度
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    //回调请求
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) throws Exception {
//                            ch.pipeline().addLast(new LoggingHandler(LogLevel.INFO));
                            //@param maxFrameLength 帧的最大长度。如果帧的长度大于此值，将抛出 {@link TooLongFrameException}。
                            //@param lengthFieldOffset 长度字段的偏移量
                            //@param lengthFieldLength 长度字段的长度
                            //@param lengthAdjustment 要添加到长度字段值的补偿值
                            //@param  从解码帧中剥离的第一个字节数initialBytesToStrip
//                            ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(2147483647, 1, 4, 0, 4));
//                            ch.pipeline().addLast(new LengthFieldPrepender(4, false));
                            if(simulate){
                                log.info("实车测试");
                                //实体对接
                                ch.pipeline().addLast(new MyDecoder());
                                ch.pipeline().addLast(new MyEncoder());
                            }else{
                                log.info("模拟小车");
                                //暂时车辆模拟
                                ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(2147483647, 0, 4, 0, 4));
                                ch.pipeline().addLast(new NettyJsonDecoder());
                                ch.pipeline().addLast(new LengthFieldPrepender(4, false));
                                ch.pipeline().addLast(new NettyJsonEncoder());
                                ch.pipeline().addLast(new IdleStateHandler(30, 10, 10));

                            }
                            ch.pipeline().addLast(new IdleStateHandler(30, 10, 10));
                            ch.pipeline().addLast(nettyAgvServerHandler);
                        }
                    })
                    //使用指定的端口设置套接字地址
                    //.localAddress(new InetSocketAddress(port))
                    //配置NioServerSocketChannel的TCP参数
                    //1、将小的数据包包装成更大的帧进行传送，提高网络的负载,即TCP延迟传输
                    .option(ChannelOption.TCP_NODELAY, true)
                    //2、服务端可连接队列数,对应TCP/IP协议listen函数中backlog参数
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    //3、设置TCP长连接,一般如果两个小时内没有数据的通信时,TCP会自动发送一个活动探测数据报文
                    .option(ChannelOption.SO_KEEPALIVE, true);
            //绑定监听端口，调用sync同步阻塞方法等待绑定操作完成，完成后返回ChannelFuture类似于JDK中Future
            ChannelFuture future = bootstrap.bind(8088).sync();
            log.info("车辆通讯服务启动成功！");
            //使用sync方法进行阻塞，等待服务端链路关闭之后Main函数才退出
            future.channel().closeFuture().sync();
            log.error("车辆通讯服务停止成功");
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            //优雅退出，释放线程池资源
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    @Override
    public void run() {
        start();
    }
}
