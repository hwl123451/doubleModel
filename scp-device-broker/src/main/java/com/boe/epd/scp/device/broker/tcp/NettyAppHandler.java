package com.boe.epd.scp.device.broker.tcp;

import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.device.broker.tcp.message.up.UpBaseMessage;
import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;
import com.boe.epd.scp.device.broker.tcp.task.NettyHandlerProperties;
import com.boe.epd.scp.device.broker.tcp.task.TaskSchedulerData;


import com.boe.epd.scp.device.broker.tcp.handler.*;

import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.boe.epd.scp.device.broker.tcp.redis.RedissonUtil;


import com.boe.epd.scp.repository.mapper.*;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import io.netty.util.concurrent.GlobalEventExecutor;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.redisson.executor.CronExpression;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.config.CronTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;


/**
 * @author 10064858
 * @date 2024/11/11 15:24
 */
@Component
@Slf4j

public class NettyAppHandler {

    String cron;
    private String host;
    private String nginxPort;

    Integer pictureMaxNum;
    int ssl;

    private final NettyHandlerProperties nettyHandlerProperties;

    String sslMessage;


    private final NettyChannel nettyChannel; // 构造器注入

    private final RedissonUtil redissonUtil;
    NettySendCallback nettySendCallback;
    TaskSchedulerData taskSchedulerData;

    private TaskScheduler taskScheduler;
    private WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;

    private MeetingMapper meetingMapper;

    private UpgradeHistoryMapper upgradeHistoryMapper;


    private UpgragePackageMapper upgragePackageMapper;


    private DoorplateMapper doorplateMapper;

    private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

    private DoorplateFlushMapper doorplateFlushMapper;

    public final ChannelGroup channelGroup = new DefaultChannelGroup("channelGroups", GlobalEventExecutor.INSTANCE);



    @Autowired
    public NettyAppHandler(NettyChannel nettyChannel,
                           RedissonUtil redissonUtil,
                           NettySendCallback nettySendCallback,
                           TaskSchedulerData taskSchedulerData,
                           WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper,
                           TaskScheduler taskScheduler,
                           MeetingMapper meetingMapper,
                           DoorplateMapper doorplateMapper,
                           DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper,
                           DoorplateFlushMapper doorplateFlushMapper,
                           UpgragePackageMapper upgragePackageMapper,
                           UpgradeHistoryMapper upgradeHistoryMapper,
                           NettyHandlerProperties nettyHandlerProperties) {

        this.nettyChannel = nettyChannel;
        this.redissonUtil = redissonUtil;
        this.nettySendCallback = nettySendCallback;
        this.taskSchedulerData = taskSchedulerData;
        this.taskScheduler = taskScheduler;
        this.meetingMapper = meetingMapper;
        this.wifiAndBluetoothDeviceMapper = wifiAndBluetoothDeviceMapper;
        this.doorplateMapper = doorplateMapper;
        this.doorplateflushDoorplatesMapper = doorplateflushDoorplatesMapper;
        this.doorplateFlushMapper = doorplateFlushMapper;
        this.upgragePackageMapper = upgragePackageMapper;
        this.upgradeHistoryMapper = upgradeHistoryMapper;
        this.nettyHandlerProperties = nettyHandlerProperties;

        log.info("NettyAppHandler 构造完成，仅完成依赖注入");
    }

    @PostConstruct
    public void init() {
        log.info("🔧 NettyAppHandler 初始化开始");

        // ====== 读取配置 ======
        this.cron = nettyHandlerProperties.getCron();
        this.host = nettyHandlerProperties.getHost();
        this.nginxPort = nettyHandlerProperties.getNginxPort();
        this.pictureMaxNum = nettyHandlerProperties.getPictureMaxNum();
        this.ssl = nettyHandlerProperties.getSsl();
        this.sslMessage = ssl == 1 ? "https://" : "http://";

        // ====== 注册 Handler ======
        nettyChannel.handlerMap.put(
                "DEVICE_ONLINE",
                new DeviceOnlineHandler(
                        this,
                        nettySendCallback,
                        wifiAndBluetoothDeviceMapper,
                        doorplateMapper
                )
        );

        nettyChannel.handlerMap.put(
                "HEART_BEAT",
                new DeviceHeartBeatHandler(
                        this,
                        nettySendCallback,
                        wifiAndBluetoothDeviceMapper,
                        doorplateMapper
                )
        );

        nettyChannel.handlerMap.put(
                "IMAGE_DISTRIBUTION",
                new ImageUpdateReplyHandler(
                        this,
                        redissonUtil,
                        taskSchedulerData,
                        host,
                        nginxPort,
                        sslMessage,
                        cron,
                        nettySendCallback,
                        wifiAndBluetoothDeviceMapper,
                        meetingMapper,
                        doorplateFlushMapper,
                        doorplateflushDoorplatesMapper
                )
        );

        nettyChannel.handlerMap.put(
                "OTA_DISTRIBUTION",
                new OTADistributionReplyHandler(
                        nettySendCallback,
                        this,
                        redissonUtil,
                        wifiAndBluetoothDeviceMapper,
                        upgradeHistoryMapper,
                        upgragePackageMapper,
                        taskSchedulerData,
                        host,
                        nginxPort,
                        sslMessage
                )
        );

        log.info("✅ NettyAppHandler 初始化完成，handlerMap size={}",
                nettyChannel.handlerMap.size());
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
        this.channelGroup.remove(channel);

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
        this.channelGroup.add(channel);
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
            channel = this.channelGroup.stream()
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


        channel.writeAndFlush(message);
        log.info("netty发送消息：{}", message);
        if (callback != null) {
            callback.finish(true);
        }
    }

    //外部调用发送
    public void sendMessage(String message, String mac, String uuid) {
        //判断这个uuid对应的任务是最新的

        String cmdIdDbNewest = meetingMapper.selectUUIDNewInDb(mac);
        try {

            if ((uuid.equals(cmdIdDbNewest)) && nettyChannel.channelMap.containsKey(mac)) {

                log.error("进入");

                String cmdKeyT = RedisKey.CMD_RECEIVE + "_" + mac + "_" + uuid + "#######";
                redissonUtil.setRBucket(cmdKeyT, 1, 90, TimeUnit.SECONDS);
                sendMsg(mac, message, nettySendCallback);
            } else {


                log.error("设备重发失败，原因 设备{}不在线", mac);
                if (!uuid.equals(cmdIdDbNewest)) {
                    taskSchedulerData.cancelTask(mac + "-" + uuid);
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage());
        }

    }


    public void sendMessageOTA(String message, String mac, String uuid) {
        //判断这个uuid对应的任务是最新的

        String cmdIdDbNewest = upgradeHistoryMapper.selectUUIDNewInDb(mac);
        try {

            if ((uuid.equals(cmdIdDbNewest)) && nettyChannel.channelMap.containsKey(mac)) {

                log.error("进入");

                String cmdKeyT = RedisKey.CMD_RECEIVE + "_" + mac + "_" + uuid + "#######";
                redissonUtil.setRBucket(cmdKeyT, 1, 90, TimeUnit.SECONDS);
                sendMsg(mac, message, nettySendCallback);
            } else {


                log.error("设备重发失败，原因 设备{}不在线", mac);
                if (!uuid.equals(cmdIdDbNewest)) {
                    taskSchedulerData.cancelTask(mac + "-" + uuid);
                }
            }

        } catch (Exception e) {
            log.error(e.getMessage());
        }

    }

    @Async("taskReSendThreadPool")
    public void createDynamicTask(String taskId, String cronExpression, String message, String mac, String uuid) {

        if (!CronExpression.isValidExpression(cronExpression)) {
            throw new IllegalArgumentException("无效的 Cron 表达式: " + cronExpression);
        }

        // 如果任务已存在，先取消旧任务
        if (taskSchedulerData.scheduledTasks.containsKey(taskId)) {
            Set<String> taskIds = taskSchedulerData.getAllTaskIdsByMac(mac);
            for (String taskId1 : taskIds) {
                taskSchedulerData.cancelTask(taskId1);
            }
        }

        log.info("创建定时任务:{}", taskId);
        sendMsg(mac, message, nettySendCallback);
        // 创建定时任务
        ScheduledTaskRegistrar scheduledTaskRegistrar = new ScheduledTaskRegistrar();
        scheduledTaskRegistrar.setTaskScheduler(taskScheduler);


        AtomicInteger counter = new AtomicInteger(0);
        taskSchedulerData.taskCounters.put(taskId, counter);
        try {
            Runnable task = () -> {
                counter.incrementAndGet();
                sendMessage(message, mac, uuid);
                // 判断是否执行了 3 次
                if (counter.get() >= 5) {
                    taskSchedulerData.cancelTask(taskId);
                }
            };
            scheduledTaskRegistrar.addCronTask(new CronTask(task, new CronTrigger(cronExpression)));
            scheduledTaskRegistrar.afterPropertiesSet();
            // 将任务添加到容器中
            ScheduledTask scheduledTask = scheduledTaskRegistrar.getScheduledTasks().stream().findFirst().orElse(null);
            if (scheduledTask != null) {
                taskSchedulerData.scheduledTasks.put(taskId, scheduledTask);
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }


    }



    @Async("taskReSendThreadPool")
    public void createDynamicTaskOTA(String taskId, String cronExpression, String message, String mac, String uuid) {

        if (!CronExpression.isValidExpression(cronExpression)) {
            throw new IllegalArgumentException("无效的 Cron 表达式: " + cronExpression);
        }

        // 如果任务已存在，先取消旧任务
        if (taskSchedulerData.scheduledTasks.containsKey(taskId)) {
            Set<String> taskIds = taskSchedulerData.getAllTaskIdsByMac(mac);
            for (String taskId1 : taskIds) {
                taskSchedulerData.cancelTask(taskId1);
            }
        }

        log.info("创建定时任务:{}", taskId);
        sendMsg(mac, message, nettySendCallback);
        // 创建定时任务
        ScheduledTaskRegistrar scheduledTaskRegistrar = new ScheduledTaskRegistrar();
        scheduledTaskRegistrar.setTaskScheduler(taskScheduler);


        AtomicInteger counter = new AtomicInteger(0);
        taskSchedulerData.taskCounters.put(taskId, counter);
        try {
            Runnable task = () -> {
                counter.incrementAndGet();
                sendMessageOTA(message, mac, uuid);
                // 判断是否执行了 3 次
                if (counter.get() >= 3) {
                    taskSchedulerData.cancelTask(taskId);
                }
            };
            scheduledTaskRegistrar.addCronTask(new CronTask(task, new CronTrigger(cronExpression)));
            scheduledTaskRegistrar.afterPropertiesSet();
            // 将任务添加到容器中
            ScheduledTask scheduledTask = scheduledTaskRegistrar.getScheduledTasks().stream().findFirst().orElse(null);
            if (scheduledTask != null) {
                taskSchedulerData.scheduledTasks.put(taskId, scheduledTask);
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }


    }


}
