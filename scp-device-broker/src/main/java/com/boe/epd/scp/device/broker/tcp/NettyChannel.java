package com.boe.epd.scp.device.broker.tcp;


import com.boe.epd.scp.device.broker.tcp.handler.SignageNettyHandler;
import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class NettyChannel {
    // key: mac, value: Channel（直接存储Channel，避免ChannelId查找）
    public final Map<String, Channel> channelMap = new ConcurrentHashMap<>();
    public  Map<String, SignageNettyHandler> handlerMap = new ConcurrentHashMap<>();
    public final ChannelGroup channelGroup = new DefaultChannelGroup("channelGroups", GlobalEventExecutor.INSTANCE);

    /**
     * 线程安全地获取并移除Channel
     */
    public Optional<Channel> removeChannelByMac(String mac) {
        return Optional.ofNullable(channelMap.remove(mac));
    }

    /**
     * 根据Channel查找对应的mac
     */
    public Optional<String> findMacByChannel(Channel channel) {
        return channelMap.entrySet().stream()
                .filter(entry -> entry.getValue().equals(channel))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
