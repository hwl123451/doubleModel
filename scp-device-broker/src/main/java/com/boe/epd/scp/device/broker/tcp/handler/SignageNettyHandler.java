package com.boe.epd.scp.device.broker.tcp.handler;

import io.netty.channel.ChannelHandlerContext;

/**
 * @author 10064858
 * @date 2024/11/11 15:44
 */
public abstract class SignageNettyHandler {
    public abstract void handle(ChannelHandlerContext ctx, Object msg);
}
