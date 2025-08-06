package com.pinai.rcs;

import com.pinai.rcs.netty.server.NettyServerRunnable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@Slf4j
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@EnableCaching
public class RcsBootstrap{

    @Autowired
    private NettyServerRunnable nettyServerRunnable;

    public static void main(String[] args) {
        SpringApplication.run(RcsBootstrap.class, args);
        log.info("swagger地址 : http://127.0.0.1:8099/api/doc.html");
    }
}
