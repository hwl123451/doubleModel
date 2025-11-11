package com.boe.epd.scp.device.broker.tcp.handler;

import com.alibaba.fastjson.JSON;

import com.boe.epd.scp.device.broker.tcp.constant.DeviceReplyMessageResultEnum;
import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;

import com.boe.epd.scp.device.broker.tcp.NettySendCallback;

import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;

import com.boe.epd.scp.device.broker.tcp.message.down.ImageDistributionMessage;
import com.boe.epd.scp.device.broker.tcp.message.down.reply.DeviceHeartBeatReplyMessage;
import com.boe.epd.scp.device.broker.tcp.message.up.DeviceOnlineMessage;


//import com.boe.signage.repository.entity.*;
//import com.boe.signage.repository.mapper.DeviceMapper;
//import com.boe.signage.repository.mapper.TaskMapper;
//import com.boe.signage.repository.mapper.TaskMergeDeviceMapper;
//import com.boe.signage.repository.mapper.TaskMergeTemplateMapper;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.net.InetSocketAddress;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author 10064858
 * @date 2024/11/11 15:43
 */
@Slf4j
public class DeviceOnlineHandler extends SignageNettyHandler {
    private static final String MAC_PATTERN = "^(([0-9a-fA-F]{2} ){5})([0-9a-fA-F]{2})$";
//    private final DeviceMapper deviceMapper;
//    private final TaskMergeDeviceMapper taskMergeDeviceMapper;
//    private final TaskMapper taskMapper;
//    private final TaskMergeTemplateMapper taskMergeTemplateMapper;
    private final NettyAppHandler nettyAppHandler;
    private final NettySendCallback nettySendCallback;







    static final String PICTURE_PATH = "/file/outBin/";
    private final String host;

    private final String port;

    private final String sslm;

    public DeviceOnlineHandler(NettyAppHandler nettyAppHandler, NettySendCallback nettySendCallback,String host, String port, String sslm) {

        this.nettyAppHandler = nettyAppHandler;
        this.nettySendCallback = nettySendCallback;

        this.host = host;
        this.port = port;
        this.sslm = sslm;
    }

    @Override
    public void handle(ChannelHandlerContext ctx, Object msg) {
        System.out.println("进入");
        log.error("asdna");
        ctx.writeAndFlush("{\"cmd\":\"HEART_BEAT\",\"direction\":4,\"mac\":\"76 BA ED FE 00 7E\",\"time\":1762857857,\"version\":\"1.0\"}#");
//        String message = msg.toString();
//        DeviceOnlineMessage onlineMessage = JSON.parseObject(message, DeviceOnlineMessage.class);
//        LocalDateTime now = LocalDateTime.now();
//        ZoneId zoneId = ZoneId.systemDefault();
//        ZonedDateTime zonedDateTime = now.atZone(zoneId);
//        long instant = zonedDateTime.toInstant().toEpochMilli();
//        long timestampInSeconds = instant / 1000;
//        DeviceHeartBeatReplyMessage deviceHeartBeatReplyMessage = DeviceHeartBeatReplyMessage.builder()
//                .mac(onlineMessage.getMac())
//                .direction(4)
//                .cmd(CmdMessageEnum.HEART_BEAT_REPLY.getCMD())
//                .version("1.0")
//                .time(timestampInSeconds)
//                .build();
//        String jsonStr = JSON.toJSONString(deviceHeartBeatReplyMessage);
//        nettyAppHandler.sendMsg(onlineMessage.getMac(), jsonStr, nettySendCallback);
//        String mac = onlineMessage.getMac();
//        if (!StringUtils.hasText(mac) || !mac.matches(MAC_PATTERN)) {
//            log.warn("设备mac不合法：{}", mac);
//        }
//
//        if (
//                (
//                        Objects.equals(onlineMessage.getResult(), DeviceReplyMessageResultEnum.DEVICE_OUTLINE.getCodeName())
//                        || Objects.equals(onlineMessage.getResult(), DeviceReplyMessageResultEnum.PICTURE_HTTP_TIME_OUT.getCodeName())
//                )
//                && onlineMessage.getCmd_id() != null) {
//            log.info(onlineMessage.getCmd_id());
//            String cmdIdDbNewest = taskMergeDeviceMapper.cmdIdNewest(mac);
//
//            log.info("cmdIdDbNewest:" + cmdIdDbNewest);
//            if (!cmdIdDbNewest.equals(onlineMessage.getCmd_id())) {
//                log.warn("该任务是旧任务，不用回复");
//                return;
//            }
//            TaskEntity taskEntity = taskMapper.selectByCmdId(onlineMessage.getCmd_id());
//            log.info("设备掉线，重新上线更新之前任务状态 设备mac:{} ", onlineMessage.getMac());
//            Integer taskId = taskMapper.existsByCmdId(onlineMessage.getCmd_id());
//
//            List<String> binPath = taskMergeTemplateMapper.getFileBinPath(taskId);
//            ImageDistributionMessage imageDistributionMessage = ImageDistributionMessage.builder()
//                    .mac(mac)
//                    .cmd(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getCMD())
//                    .direction(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getDirection())
//                    .version("1.0")
//                    .cmd_id(onlineMessage.getCmd_id())
//                    .host(host)
//                    .port(port)
//                    .side(1)
//                    .ssl(sslm)
//                    //这里是测试图片
//                    .path(PICTURE_PATH + binPath.get(0))
//                    .build();
//            String jsonStr1 = JSON.toJSONString(imageDistributionMessage);
//
//            log.info("设备{}回复:  {}", mac, jsonStr1);
//
//            try {
//                Thread.sleep(1000);
//            } catch (Exception e) {
//
//            }
//
//            nettyAppHandler.sendMsg(mac, jsonStr1, nettySendCallback);
//
//
//            taskMergeDeviceMapper.updateByDeviceOnlineByTaskMergeFinishTask(onlineMessage.getCmd_id(),onlineMessage.getMac(), Integer.valueOf(onlineMessage.getResult()));
//        }
//
//        InetSocketAddress ipSocket = (InetSocketAddress) ctx.channel().remoteAddress();
//        String clientIp = ipSocket.getAddress().getHostAddress();
//        String messageWifiName = onlineMessage.getWifi_name();
//        String messageWifiNameDb =   messageWifiName.replace("/1","#");
//        DeviceEntity deviceInDb = deviceMapper.getByMac(mac);
//        DeviceEntity deviceEntity = DeviceEntity.builder()
//                .battery(String.valueOf(onlineMessage.getBattery()))
//                .mac(mac)
//                .ipAddress(clientIp)
//                .epdSize(onlineMessage.getEpdsize())
//                .rssi(String.valueOf(onlineMessage.getRssi()))
//                .fwVersion(onlineMessage.getFw_version())
//                .reportTime(now)
//                .dip(onlineMessage.getDip())
//                .keepAlive(onlineMessage.getKeep_alive())
//                .wifiName(messageWifiNameDb)
//                .fwType(onlineMessage.getFw_type())
//                .offlineState(0)
//                .build();
//        if(deviceInDb!=null){
//            deviceEntity.setEpdSize(deviceInDb.getEpdSize()); // 保持原 epdSize 不变
//            deviceEntity.setCreateTime(deviceInDb.getCreateTime()); // 保持原创建时间不变
//            int res = deviceMapper.updateByMac(deviceEntity);
//            if (res <= 0) {
//                log.error("更新设备失败: " + mac);
//            }
//        }else {
//            // 设备不存在，插入新设备
//            deviceEntity.setCreateTime(now);
//            deviceMapper.insert(deviceEntity);
//        }


    }

}
