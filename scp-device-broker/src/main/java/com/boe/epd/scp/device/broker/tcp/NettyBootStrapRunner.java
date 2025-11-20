package com.boe.epd.scp.device.broker.tcp;


import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.buffer.Unpooled;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.DelimiterBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.CharsetUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;


/**
 * @author 10064858
 * @date 2024/11/11 15:09
 */

@Component
@Slf4j
@RequiredArgsConstructor // 使用Lombok构造器注入
public class NettyBootStrapRunner implements ApplicationRunner, ApplicationListener<ContextClosedEvent> {
    @Value("${netty.port}")
    private int port;
    private Channel serverChannel;


    // 注入Handler所需的依赖，而不是Handler本身

    private final NettyServerHandler nettyServerHandler;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("启动Netty服务，端口: {}", port);
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup(1); // 优化Worker线程数
        try {
            ServerBootstrap serverBootstrap = new ServerBootstrap()
                    .group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.SO_RCVBUF, 1024 * 1024) // 设置接收缓冲区大小为 1MB
                    .childOption(ChannelOption.SO_SNDBUF, 1024 * 1024) // 设置发送缓冲区大小为 1MB

                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childOption(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT) // 添加内存池

                    .localAddress(new InetSocketAddress(this.port))
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel socketChannel) {
                            ChannelPipeline pipeline = socketChannel.pipeline();
                            pipeline.addLast("idle", new IdleStateHandler(5, 0, 0, TimeUnit.MINUTES));
                            pipeline.addLast(new DelimiterBasedFrameDecoder(4096, Unpooled.copiedBuffer("#".getBytes())));
                            pipeline.addLast("decoder", new StringDecoder(CharsetUtil.UTF_8));
                            pipeline.addLast("encoder", new StringEncoder(CharsetUtil.UTF_8));
                            // 这里是服务器30s给设备发送心跳
                            //pipeline.addLast(new HeartbeatHandler(socketChannel.eventLoop()));

                            pipeline.addLast(nettyServerHandler);
                        }
                    });
            ChannelFuture channelFuture = serverBootstrap.bind().sync();
            this.serverChannel = channelFuture.channel();

            log.info("Netty服务器启动成功，监听端口: {}", port);

            // 等待服务器通道关闭
            channelFuture.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            log.error("Netty服务器被中断", e);
            Thread.currentThread().interrupt();
        } finally {
            log.info("正在优雅关闭Netty服务器...");
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        if (this.serverChannel != null) {
            log.info("Spring容器关闭，正在关闭Netty服务器...");
            this.serverChannel.close();
        }
    }
}
