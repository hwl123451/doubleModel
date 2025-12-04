package com.boe.epd.scp.device.broker.tcp.handler;

import com.alibaba.fastjson.JSON;


import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;
import com.boe.epd.scp.device.broker.tcp.comconfig.StringCommonUtils;
import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;
import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;
import com.boe.epd.scp.device.broker.tcp.NettySendCallback;


import com.boe.epd.scp.device.broker.tcp.message.down.OtaDistributionMessage;
import com.boe.epd.scp.device.broker.tcp.message.up.reply.OTADistributionReply;


import com.boe.epd.scp.device.broker.tcp.redis.RedissonUtil;

import com.boe.epd.scp.device.broker.tcp.task.TaskSchedulerData;
import com.boe.epd.scp.repository.entity.OtaEntity;
import com.boe.epd.scp.repository.entity.UpgradePackageEntity;
import com.boe.epd.scp.repository.enums.UpgradeStatusEnum;
import com.boe.epd.scp.repository.mapper.UpgradeHistoryMapper;
import com.boe.epd.scp.repository.mapper.UpgragePackageMapper;
import com.boe.epd.scp.repository.mapper.WifiAndBluetoothDeviceMapper;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
public class OTADistributionReplyHandler extends SignageNettyHandler {
    private static final String MAC_PATTERN = "^(([0-9a-fA-F]{2} ){5})([0-9a-fA-F]{2})$";
//    private final DeviceMapper deviceMapper;
//    private final OtaDistributionMapper otaDistributionMapper;
//    private final OtaMapper otaMapper;

    private final WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;
    private final NettyAppHandler nettyAppHandler;

    private final TaskSchedulerData taskSchedulerData;

    private final RedissonUtil redissonUtil;

    private final NettySendCallback nettySendCallback;

    private final UpgradeHistoryMapper upgradeHistoryMapper;

    private final  UpgragePackageMapper upgragePackageMapper;

    private final String host;

    private final String port;

    private final String sslm;




    public OTADistributionReplyHandler(NettySendCallback nettySendCallback, NettyAppHandler nettyAppHandler, RedissonUtil redissonUtil,
                                       WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper,UpgradeHistoryMapper upgradeHistoryMapper,
                                       UpgragePackageMapper upgragePackageMapper
            ,TaskSchedulerData taskSchedulerData,  String host, String port, String sslm) {

        this.redissonUtil = redissonUtil;
        this.taskSchedulerData =taskSchedulerData;
        this.wifiAndBluetoothDeviceMapper=wifiAndBluetoothDeviceMapper;
        this.upgradeHistoryMapper=upgradeHistoryMapper;
        this.upgragePackageMapper=upgragePackageMapper;
        this.host=host;
        this.port=port;
        this.sslm=sslm;
        this.nettyAppHandler =nettyAppHandler;
        this.nettySendCallback=nettySendCallback;
    }




    @Override
    public void handle(ChannelHandlerContext ctx, Object msg) {
        // 1. 解析与基础校验
        OTADistributionReply reply = JSON.parseObject(msg.toString(), OTADistributionReply.class);
        String mac = reply.getMac();

        if (!isValidMac(mac) || !deviceExists(mac)) {
            return;
        }

        // 2. 命令接收确认分支（快速路径）
        if (isCmdReceived(reply)) {
            handleCmdReceived(mac, reply.getCmd_id());
            String key = RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+mac + "_" +reply.getCmd_id()+ "*";
            long deleted =  redissonUtil.deleteKeysByPattern(key);

            return;
        }

//        if(receive_BUSY(reply)){
//            return;
//        }

        // 3. 获取OTA元数据
        UpgradePackageEntity otaEntity = getOtaEntity(mac, reply.getCmd_id());
        if (otaEntity == null) {
            log.warn("未找到OTA任务: mac={}, cmd_id={}", mac, reply.getCmd_id());
            return;
        }

        // 4. 核心分发逻辑（策略模式）
        OtaStrategy strategy = determineStrategy(reply);
        executeStrategy(strategy, reply, otaEntity);

        // 5. 原子性递减Redis计数器
        decrementRetryCount(reply.getCmd(), reply.getCmd_id());
    }

// ========= 辅助方法 =========

    // 基础校验
    private boolean isValidMac(String mac) {
        if (!StringUtils.hasText(mac) || !mac.matches(MAC_PATTERN)) {
            log.warn("设备mac不合法：{}", mac);
            return false;
        }
        return true;
    }


    private boolean receive_BUSY(OTADistributionReply reply){
        String cmdKeyT = RedisKey.OTA_DEVICE_COUNT + "_" + reply.getMac() + "_" + reply.getCmd_id() + "#######";
//        redissonUtil.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);
        RBucket<Integer> bucket = redissonUtil.getRBucket(cmdKeyT);
        Integer count = bucket.get();

        if(count>=3){
            return true;
        }else {
            count++;
        }
        redissonUtil.setRBucket(cmdKeyT, count, 120, TimeUnit.SECONDS);
        return false;
    }


    private boolean deviceExists(String mac) {
        return Boolean.TRUE.equals(wifiAndBluetoothDeviceMapper.exists(mac));
    }

    // 命令接收处理
    private boolean isCmdReceived(OTADistributionReply reply) {
        return reply.getCmdReceiveOK() != null && reply.getCmdReceiveOK() == 1;
    }

    private void handleCmdReceived(String mac, String cmdId) {
        upgradeHistoryMapper.statusUpdate(UpgradeStatusEnum.UPGRADING.getCode(),LocalDateTime.now(), Integer.valueOf(cmdId));
        taskSchedulerData.cancelTask(mac + "-" + cmdId);
    }

    // 获取OTA实体
    private UpgradePackageEntity getOtaEntity(String mac, String cmdId) {
        Integer otaId  =  upgradeHistoryMapper.getUpgradePackageIdDoubleModel(mac,cmdId);

        return otaId == null ? null : upgragePackageMapper.selectById(otaId);
    }

    // 策略判断（核心逻辑）
    private OtaStrategy determineStrategy(OTADistributionReply reply) {
        int total = reply.getTotalNum();
        int current = reply.getCurrentNum();
        boolean success = "1".equals(reply.getResult());

        if (isLastPacket(total, current) && success) {
            return OtaStrategy.UPDATE_SUCCESS;
        }
        if (needResend(total, current, success)) {
            return OtaStrategy.RESEND_PACKET;
        }
        if (total == 2 && current == 1 && success) {
            return OtaStrategy.SEND_NEXT_PACKET;
        }
        return OtaStrategy.RESEND_PACKET; // 默认策略
    }

    private boolean isLastPacket(int total, int current) {
        return total == 1 || (total == 2 && current == 2);
    }

    private boolean needResend(int total, int current, boolean success) {
        return (total == 1 && !success) ||
                (total == 2 && current == 2 && !success) ||
                (total == 2 && current == 1 && !success);
    }

    // 策略执行
    private void executeStrategy(OtaStrategy strategy, OTADistributionReply reply, UpgradePackageEntity otaEntity) {
        String mac = reply.getMac();
        String cmdId = reply.getCmd_id();
        String version = reply.getVersion();

        switch (strategy) {
            case UPDATE_SUCCESS:
                updateOtaSuccess(cmdId);
                break;
            case SEND_NEXT_PACKET:
                sendOtaPacket(mac, cmdId, otaEntity, reply,"SEND_NEXT_PACKET");
                break;
            case RESEND_PACKET:
                sendOtaPacket(mac, cmdId, otaEntity, reply,"RESEND_PACKET");
                break;
        }
    }

    private void updateOtaSuccess( String cmdId) {
        upgradeHistoryMapper.statusUpdate(UpgradeStatusEnum.UPGRADED.getCode(),LocalDateTime.now(), Integer.valueOf(cmdId));

    }

    private void sendOtaPacket(String mac, String cmdId,UpgradePackageEntity otaEntity,OTADistributionReply reply,String state) {
        List<String> otaFileNameList = StringCommonUtils.covertFilename2List(otaEntity.getFileName());
        String fileSendName=otaFileNameList.get(0);
        Integer current=1;
        if(state.equals("SEND_NEXT_PACKET")&& otaFileNameList.size()==2){
            fileSendName=otaFileNameList.get(1);
            current=2;
        }
        if(state.equals("RESEND_PACKET") &&reply.getTotalNum()==2 ){
            fileSendName=otaFileNameList.get(reply.getCurrentNum()-1);
            current=reply.getCurrentNum();
        }




        OtaDistributionMessage message = OtaDistributionMessage.builder()
                .mac(mac)
                .cmd(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getCMD())
                .direction(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getDirection())
                .cmd_id(cmdId)
                .version("1.0")
                .host(host)
                .port(port)
                .currentNum(current)
                .totalNum(otaFileNameList.size())
                .path("/file/upgrade/" + fileSendName)
                .ssl(sslm)
                .build();

        String jsonStr = JSON.toJSONString(message);
        nettyAppHandler.sendMsg(mac, jsonStr, nettySendCallback);
    }

    // Redis原子递减（Lua脚本保证原子性）
    private void decrementRetryCount(String cmd, String cmdId) {
        String key = RedisKey.OTA_DISTRIBUTION + cmd + "_" + cmdId;
        RLock lock = redissonUtil.getRLock(cmdId);

        try {
            lock.lock();
            RBucket<Integer> bucket = redissonUtil.getRBucket(key);
            Integer count = bucket.get();

            if (count != null && count > 0) {
                bucket.set(count - 1, 120, TimeUnit.SECONDS);
            }
        } finally {
            lock.unlock();
        }
    }

    // 策略枚举
    private enum OtaStrategy {
        UPDATE_SUCCESS,    // 更新成功
        SEND_NEXT_PACKET,  // 发送下一包
        RESEND_PACKET      // 重发当前包
    }


}

