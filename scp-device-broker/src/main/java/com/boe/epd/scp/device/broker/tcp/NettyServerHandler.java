package com.boe.epd.scp.device.broker.tcp;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.channel.ChannelInboundHandlerAdapter;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.channels.ClosedChannelException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author 10064858
 * @date 2024/11/11 15:22
 */
@Service
@Slf4j
@ChannelHandler.Sharable // 保留Sharable，但确保无状态
@RequiredArgsConstructor // 构造器注入，确保依赖不为null
public class NettyServerHandler extends ChannelInboundHandlerAdapter {

    private final NettyAppHandler messageHandler; // final确保线程安全
    private final NettyChannel nettyChannel; // final确保线程安全

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        log.error("msg"+msg);
        messageHandler.channelRead(ctx, msg);
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        log.info("新的客户端链接---id:{}---地址:{}",
                ctx.channel().id().asShortText(), ctx.channel().remoteAddress());
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        // 使用封装的安全方法查找mac
        String mac = nettyChannel.findMacByChannel(ctx.channel()).orElse(null);

        if (mac != null) {
            log.info("客户端断开链接 --- id:{} --- 地址:{} --- 设备mac:{}",
                    ctx.channel().id().asShortText(), ctx.channel().remoteAddress(), mac);
            nettyChannel.removeChannelByMac(mac);
        } else {
            log.info("未知客户端断开链接 --- id:{} --- 地址:{}",
                    ctx.channel().id().asShortText(), ctx.channel().remoteAddress());
        }

        ctx.channel().close(); // 确保关闭
    }




    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        String remoteAddr = ctx.channel().remoteAddress().toString();

        if (cause instanceof IOException) {
            String msg = cause.getMessage();
            if ("Connection reset by peer".equals(msg) || cause instanceof java.nio.channels.ClosedChannelException) {
                log.warn("Client connection reset: {}", remoteAddr);
            }
        } else {
            log.error("客户端发生异常 --- id:{} --- 地址:{}",
                    ctx.channel().id().asShortText(), remoteAddr, cause);
        }

        ctx.close(); // 统一关闭
    }
}
