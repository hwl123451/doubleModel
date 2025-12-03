package com.boe.epd.scp.device.broker.tcp.handler;

import com.alibaba.fastjson.JSON;

import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;
import com.boe.epd.scp.device.broker.tcp.NettySendCallback;


import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;

import com.boe.epd.scp.device.broker.tcp.message.down.reply.DeviceHeartBeatReplyMessage;
import com.boe.epd.scp.device.broker.tcp.message.up.DeviceHeartbeatMessage;
//import com.boe.signage.repository.entity.DeviceEntity;
//import com.boe.signage.repository.mapper.DeviceBindMapper;
//import com.boe.signage.repository.mapper.DeviceMapper;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.WifiAndBluetoothDeviceEntity;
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
public class DeviceHeartBeatHandler extends SignageNettyHandler {
    private static final String MAC_PATTERN = "^(([0-9a-fA-F]{2} ){5})([0-9a-fA-F]{2})$";


    private final NettyAppHandler nettyAppHandler;


    private final NettySendCallback nettySendCallback;

    private final WifiAndBluetoothDeviceMapper deviceMapper;

    private final DoorplateMapper doorplateMapper;


    public DeviceHeartBeatHandler(NettyAppHandler nettyAppHandler, NettySendCallback nettySendCallback,WifiAndBluetoothDeviceMapper deviceMapper,DoorplateMapper doorplateMapper) {
        this.doorplateMapper=doorplateMapper;
        this.nettyAppHandler =nettyAppHandler;
        this.nettySendCallback=nettySendCallback;
        this.deviceMapper=deviceMapper;
    }

    @Override
    public void handle(ChannelHandlerContext ctx, Object msg) {
        String message = msg.toString();
        DeviceHeartbeatMessage heartbeatMessage = JSON.parseObject(message, DeviceHeartbeatMessage.class);
        String mac = heartbeatMessage.getMac();
        if (!StringUtils.hasText(mac) || !mac.matches(MAC_PATTERN)) {
            log.warn("设备mac不合法：{}", mac);
        }
        InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = ipSocket.getAddress().getHostAddress();
        String messageWifiName = heartbeatMessage.getWifi_name();
        String messageWifiNameDb =   messageWifiName.replace("/1","#");
        WifiAndBluetoothDeviceEntity deviceEntity =WifiAndBluetoothDeviceEntity.builder()
                .battery(String.valueOf(heartbeatMessage.getBattery()))
                .mac(mac)
                .ipAddress(clientIp)
                .rssi(String.valueOf(heartbeatMessage.getRssi()))
                .fwVersion(heartbeatMessage.getFw_version())
                .reportTime(LocalDateTime.now())
                .dip(heartbeatMessage.getDip())
                .wifiName(messageWifiNameDb)
                .fwType(heartbeatMessage.getFw_type())
                .keepAlive(heartbeatMessage.getKeep_alive())
                .build();

        deviceMapper.updateByMac(deviceEntity);
        LocalDateTime now = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zonedDateTime = now.atZone(zoneId);
        long instant = zonedDateTime.toInstant().toEpochMilli();
        long timestampInSeconds = instant / 1000;


        DoorplateEntity entity=DoorplateEntity.builder()
                .mac(mac)
                .version(heartbeatMessage.getFw_version())
                .rssi(String.valueOf(heartbeatMessage.getRssi()))
                .battery(heartbeatMessage.getBattery())
                .temperature(heartbeatMessage.getTemperature())
                .epdsize(heartbeatMessage.getEpdsize())
                .build();
        Integer count = doorplateMapper.countByMac(mac);
        if(count>0){
            doorplateMapper.updateDeviceInfoByMac(entity);
        }
        DeviceHeartBeatReplyMessage deviceHeartBeatReplyMessage = DeviceHeartBeatReplyMessage.builder()
                .mac(heartbeatMessage.getMac())
                .cmd(CmdMessageEnum.HEART_BEAT_REPLY.getCMD())
                .direction(4)
                .version("1.0")
                .time(timestampInSeconds)
                .build();
        String jsonStr = JSON.toJSONString(deviceHeartBeatReplyMessage);
        log.info("心跳回复:"+jsonStr);
        nettyAppHandler.sendMsg(heartbeatMessage.getMac(),jsonStr,nettySendCallback);
    }


}
