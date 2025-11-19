package com.boe.epd.scp.device.broker.tcp.handler;

import com.alibaba.fastjson.JSON;

import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;

import com.boe.epd.scp.device.broker.tcp.NettySendCallback;

import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;

import com.boe.epd.scp.device.broker.tcp.message.down.reply.DeviceHeartBeatReplyMessage;
import com.boe.epd.scp.device.broker.tcp.message.up.DeviceOnlineMessage;


//import com.boe.signage.repository.entity.*;
//import com.boe.signage.repository.mapper.DeviceMapper;
//import com.boe.signage.repository.mapper.TaskMapper;
//import com.boe.signage.repository.mapper.TaskMergeDeviceMapper;
//import com.boe.signage.repository.mapper.TaskMergeTemplateMapper;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.WifiAndBluetoothDeviceEntity;
import com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum;
import com.boe.epd.scp.repository.mapper.DoorplateMapper;
import com.boe.epd.scp.repository.mapper.WifiAndBluetoothDeviceMapper;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * @author 10064858
 * @date 2024/11/11 15:43
 */
@Slf4j
public class DeviceOnlineHandler extends SignageNettyHandler {
    private static final String MAC_PATTERN = "^(([0-9a-fA-F]{2} ){5})([0-9a-fA-F]{2})$";
    private WifiAndBluetoothDeviceMapper deviceMapper;

    private final NettyAppHandler nettyAppHandler;
    private final NettySendCallback nettySendCallback;

    private final DoorplateMapper doorplateMapper;


    public DeviceOnlineHandler(NettyAppHandler nettyAppHandler, NettySendCallback nettySendCallback, WifiAndBluetoothDeviceMapper deviceMapper, DoorplateMapper doorplateMapper) {

        this.nettyAppHandler = nettyAppHandler;
        this.nettySendCallback = nettySendCallback;
        this.doorplateMapper=doorplateMapper;
        this.deviceMapper=deviceMapper;

    }

    @Override
    public void handle(ChannelHandlerContext ctx, Object msg) {
        System.out.println("进入");
        log.error("asdna");
        //ctx.writeAndFlush("{\"cmd\":\"HEART_BEAT\",\"direction\":4,\"mac\":\"76 BA ED FE 00 7E\",\"time\":1762857857,\"version\":\"1.0\"}#");
        String message = msg.toString();
        DeviceOnlineMessage onlineMessage = JSON.parseObject(message, DeviceOnlineMessage.class);
        LocalDateTime now = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = now.atZone(zoneId);
        long instant = zonedDateTime.toInstant().toEpochMilli();
        long timestampInSeconds = instant / 1000;
        DeviceHeartBeatReplyMessage deviceHeartBeatReplyMessage = DeviceHeartBeatReplyMessage.builder()
                .mac(onlineMessage.getMac())
                .direction(4)
                .cmd(CmdMessageEnum.HEART_BEAT_REPLY.getCMD())
                .version("1.0")
                .time(timestampInSeconds)
                .build();
        String jsonStr = JSON.toJSONString(deviceHeartBeatReplyMessage);
        nettyAppHandler.sendMsg(onlineMessage.getMac(), jsonStr, nettySendCallback);
        String mac = onlineMessage.getMac();
        if (!StringUtils.hasText(mac) || !mac.matches(MAC_PATTERN)) {
            log.warn("设备mac不合法：{}", mac);
        }


        InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = ipSocket.getAddress().getHostAddress();
        String messageWifiName = onlineMessage.getWifi_name();
        String messageWifiNameDb =   messageWifiName.replace("/1","#");
        WifiAndBluetoothDeviceEntity deviceInDb= deviceMapper.getByMac(mac);
        Integer count = doorplateMapper.countByMac(mac);

        WifiAndBluetoothDeviceEntity deviceEntity = WifiAndBluetoothDeviceEntity.builder()
                .battery(String.valueOf(onlineMessage.getBattery()))
                .mac(mac)
                .ipAddress(clientIp)
                .epdSize(onlineMessage.getEpdsize())
                .rssi(String.valueOf(onlineMessage.getRssi()))
                .fwVersion(onlineMessage.getFw_version())
                .reportTime(now)
                .dip(onlineMessage.getDip())
                .keepAlive(onlineMessage.getKeep_alive())
                .wifiName(messageWifiNameDb)
                .fwType(onlineMessage.getFw_type())
                .build();
        Integer epd_size=0;
        if(onlineMessage.getEpdsize().equals(WifiDeviceEpdSizeEnum.CG_7_4.getScreenType())){
            epd_size=3;
        }
        DoorplateEntity entity=DoorplateEntity.builder()
                .mac(mac)
                .version(onlineMessage.getFw_version())
                .rssi(String.valueOf(onlineMessage.getRssi()))
                .battery(onlineMessage.getBattery())
                .temperature(onlineMessage.getTemperature())
                .epdsize( epd_size)
                .build();
        if(count>0){
            doorplateMapper.updateDeviceInfoByMac(entity);
        }

        if(deviceInDb!=null){
            deviceEntity.setEpdSize(deviceInDb.getEpdSize()); // 保持原 epdSize 不变
            deviceEntity.setCreateTime(deviceInDb.getCreateTime()); // 保持原创建时间不变
            int res = deviceMapper.updateByMac(deviceEntity);
            if (res <= 0) {
                log.error("更新设备失败: " + mac);
            }
        }else {
            // 设备不存在，插入新设备
            deviceEntity.setCreateTime(now);
            deviceMapper.insert(deviceEntity);
        }


    }

}
