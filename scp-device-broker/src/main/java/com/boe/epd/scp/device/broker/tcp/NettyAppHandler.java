package com.boe.epd.scp.device.broker.tcp;

import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.device.broker.tcp.message.up.UpBaseMessage;
import com.boe.epd.scp.device.broker.tcp.task.TaskSchedulerData;


import com.boe.epd.scp.device.broker.tcp.handler.*;

import java.util.Optional;

import com.boe.epd.scp.device.broker.tcp.redis.RedissonUtil;


import com.boe.epd.scp.repository.mapper.WifiAndBluetoothDeviceMapper;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.scheduling.annotation.Async;

import org.springframework.stereotype.Component;




/**
 * @author 10064858
 * @date 2024/11/11 15:24
 */
@Component
@Slf4j

public class NettyAppHandler {

    @Value("${cron.taskReSend}")
    String cron;


    @Value("${application.signage-host}")
    private String host;
    @Value("${application.signage-port}")
    private String nginxPort;
//    @Value("${file.outBin}")
//    private String outBinPath;

    @Value("${application.picture-pack-num}")
    Integer pictureMaxNum;
    @Value("${application.ssl}")
    int ssl;

    String sslMessage ;
//    @Resource
//    private DeviceMapper deviceMapper;
//    @Resource
//    private TaskMapper taskMapper;
//
//    @Resource
//    private OtaMapper otaMapper;
//    @Resource
//    private TaskMergeDeviceMapper taskMergeDeviceMapper;
//    @Resource
//    private DeviceBindMapper deviceBindMapper;
//    @Resource
//    OtaDistributionMapper otaDistributionMapper;
//    @Resource
//    TaskMergeTemplateMapper taskMergeTemplateMapper;

    private final NettyChannel nettyChannel; // 构造器注入
    private final RedissonUtil redissonUtil;
    NettySendCallback nettySendCallback;
    TaskSchedulerData taskSchedulerData;

    WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;

    // ✅ 显式构造函数（确保依赖注入）
    @Autowired
    public NettyAppHandler(NettyChannel nettyChannel,
                           RedissonUtil redissonUtil,
                           NettySendCallback nettySendCallback,
                           TaskSchedulerData taskSchedulerData,WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper) {
        log.info("🔧 NettyAppHandler 构造函数开始注入依赖...");

        // ✅ 防御性检查
        if (nettyChannel == null) {
            throw new IllegalStateException("NettyChannel注入失败！");
        }

        this.nettyChannel = nettyChannel;
        this.redissonUtil = redissonUtil;
        this.nettySendCallback = nettySendCallback;
        this.taskSchedulerData = taskSchedulerData;
        nettyChannel.handlerMap.put("DEVICE_ONLINE", new DeviceOnlineHandler(this, nettySendCallback, wifiAndBluetoothDeviceMapper));
        nettyChannel.handlerMap.put("HEART_BEAT", new DeviceHeartBeatHandler(this, nettySendCallback,wifiAndBluetoothDeviceMapper));
        nettyChannel.handlerMap.put("IMAGE_DISTRIBUTION", new ImageUpdateReplyHandler(this,  redissonUtil,    taskSchedulerData, host, nginxPort, sslMessage, cron,nettySendCallback));
        nettyChannel.handlerMap.put("OTA_DISTRIBUTION", new OTADistributionReplyHandler(nettySendCallback,this, redissonUtil,taskSchedulerData,host,nginxPort,sslMessage));

        log.info("✅ NettyAppHandler 构造函数完成，nettyChannel: {}", nettyChannel.hashCode());
    }




    @Async("nettyChannelReadClientThreadPool")
    public void channelRead(ChannelHandlerContext ctx, Object msg) {

        try {
            String message = msg.toString();
            log.info("收到上报信息：{}", message);
            UpBaseMessage upBaseMessage = JSON.parseObject(message, UpBaseMessage.class);
            String mac = upBaseMessage.getMac();



            processMessage(ctx, msg, mac, upBaseMessage);

        } finally {
            ReferenceCountUtil.release(msg);
        }
    }

    public void removeChannel(Channel channel) {
        if (channel == null) {
            return;
        }

        // 从channelGroup移除
        nettyChannel.channelGroup.remove(channel);

        // 从channelMap中移除对应的mac
        if (channel.isOpen()) {
            channel.close();
        }

        nettyChannel.findMacByChannel(channel)
                .ifPresent(mac -> nettyChannel.channelMap.remove(mac));
    }

    private void processMessage(ChannelHandlerContext ctx, Object msg, String mac, UpBaseMessage upBaseMessage) {
        Channel channel = ctx.channel();

        // 检查是否需要更新Channel绑定
        Channel existingChannel = nettyChannel.channelMap.get(mac);
        if (existingChannel != null && existingChannel != channel) {
            log.warn("设备{}更新端口, 重新绑定", mac);
            nettyChannel.channelMap.remove(mac);
            removeChannel(existingChannel);
        }

        String cmd = upBaseMessage.getCmd();
        SignageNettyHandler handler = nettyChannel.handlerMap.get(cmd);
        if (handler == null) {
            log.warn("无效的上报指令：{}", cmd);
            return;
        }
        // 注册当前Channel
        nettyChannel.channelGroup.add(channel);
        AttributeKey<String> key = AttributeKey.valueOf("mac");
        channel.attr(key).set(mac);
        nettyChannel.channelMap.put(mac, channel);

        // 处理业务逻辑


        handler.handle(ctx, msg);
    }


    public void sendMsg(String mac, String messageOld, NettySendCallback callback) {
        String message = messageOld + "#";

        // 从channelMap查找，如果不存在再从channelGroup查找
        Channel channel = nettyChannel.channelMap.get(mac);

        // 如果在map中没找到，遍历channelGroup查找
        if (channel == null) {
            AttributeKey<String> macKey = AttributeKey.valueOf("mac");
            channel = nettyChannel.channelGroup.stream()
                    .filter(ch -> mac.equals(ch.attr(macKey).get()))
                    .findFirst()
                    .orElse(null);
        }

        // 检查Channel是否有效
        if (channel == null || !channel.isActive()) {
            log.error("发送失败!!! 设备:{}, 原因:设备不在线或Channel已关闭", mac);
            if (callback != null) {
                callback.finish(false);
            }
            // 清理无效的channel
            if (channel != null) {
                removeChannel(channel);
            }
            return;
        }

        log.info("netty发送消息：{}", message);
        channel.writeAndFlush(message);

        if (callback != null) {
            callback.finish(true);
        }
    }
    //外部调用发送
//    public void sendMessage(String message, String mac, String uuid) {
//        //判断这个uuid对应的任务是最新的
//        String cmdIdDbNewest = taskMergeDeviceMapper.cmdIdNewest(mac);
//        String cmdIdDbOTANewest = otaDistributionMapper.cmdIdNewest(mac);
//        try {
//
//            if ((uuid.equals(cmdIdDbNewest) ||uuid.equals( cmdIdDbOTANewest))&& nettyChannel.channelMap.containsKey(mac)) {
//
//                log.error("进入");
//
//                String cmdKeyT = RedisKey.CMD_RECEIVE + "_" + mac + "_" + uuid + "#######";
//                redissonUtil.setRBucket(cmdKeyT, 1, 90, TimeUnit.SECONDS);
//                sendMsg(mac, message, nettySendCallback);
//            } else {
//                log.error("设备重发失败，原因 设备{}不在线", mac);
//                if (!uuid.equals(cmdIdDbNewest)) {
//                    taskSchedulerData.cancelTask(mac + "-" + uuid);
//                }
//            }
//
//        } catch (Exception e) {
//            log.error(e.getMessage());
//        }
//
//    }



}
