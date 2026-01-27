package com.boe.epd.scp.application.service;

import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.criteria.DoubleModelOTATaskCriteria;
import com.boe.epd.scp.device.broker.Device;
import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;
import com.boe.epd.scp.device.broker.tcp.NettyChannel;
import com.boe.epd.scp.device.broker.tcp.NettySendCallback;
import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;
import com.boe.epd.scp.device.broker.tcp.constant.TaskSendMessageResend;
import com.boe.epd.scp.device.broker.tcp.message.down.ImageDistributionMessage;
import com.boe.epd.scp.device.broker.tcp.message.down.OtaDistributionMessage;
import com.boe.epd.scp.device.broker.tcp.redis.RedissonUtil;
import com.boe.epd.scp.device.broker.util.StringCommonUtils;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.util.TftpInfo;
import com.boe.epd.scp.infrastructure.util.URLUtils;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
import com.boe.epd.scp.repository.entity.*;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.enums.UpgradeStatusEnum;
import com.boe.epd.scp.repository.enums.UpgradeType;
import com.boe.epd.scp.repository.enums.WifiDeviceFlushStatusEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.transformer.StreamTransformer;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;

import java.net.MalformedURLException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.boe.epd.scp.infrastructure.util.RedissionUtils;

import javax.annotation.Resource;


@Slf4j
@Service
public class DistributionTask {

    @Resource
    NettyChannel nettyChannel;


    @Resource
    private RedissonUtil redissonUtil;

    private static final Pattern VER_PATTERN = Pattern.compile("^\\d+\\.(\\d+)\\.(\\d+)$");
    private static final Map<String, Integer> SIDE_MAP = Map.of(
            "ab", 1,
            "a", 2,
            "b", 3

    );
    @Value("${application.image-bin-url}")
    private String preBinPath;

    @Value("${application.ssl}")
    int ssl;
    @Resource
    NettySendCallback nettySendCallback;
    @Resource
    NettyAppHandler nettyAppHandler;
    @Resource
    private RedissionUtils redissonUtil1;

    @Resource
    private MeetingMapper meetingMapper;


    @Autowired
    private UpgradeHistoryMapper upgradeHistoryMapper;

    @Resource
    private WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;


    @Autowired
    private UpgragePackageMapper upgragePackageMapper;

    @Autowired
    private DoorplateFlushMapper doorplateFlushMapper;
    @Autowired
    private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;




    @Async("taskReSendThreadPool")
    public void sendMessage2Device(OrderEntity entity, RefreshCardBo cardBo,String uuid) {

        String mac = cardBo.getMac();
        String cmdId = entity.getCmdId();
        //设置过期时间


        String cmdKeyT = RedisKey.CMD_RECEIVE + "_" + cardBo.getMac() + "_" + entity.getCmdId() + "#######";
        //deleteIfExists(cmdKeyT); // 先删除已存在的

        redissonUtil1.deleteKeysByPattern(RedisKey.CMD_RECEIVE + "_" + cardBo.getMac()+"*");
        redissonUtil1.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);


        log.info("进入发送, mac: {}, cmdId: {}", mac, cmdId);
        String keyT = entity.getCmdId();
        redissonUtil1.setRBucket(keyT + "######" + RedisKey.TASK_TIME_OUT, "1", 240, TimeUnit.SECONDS);


        // ============ 3. 解析图片URL（增强异常处理） ============
        String ulrWithPath = preBinPath + entity.getBinPath();
        String host, port, path;
        try {
            host = URLUtils.extractHost(ulrWithPath);
            port = String.valueOf(URLUtils.extractPort(ulrWithPath));
            path = URLUtils.extractPath(ulrWithPath);
        } catch (MalformedURLException e) {
            log.error("TFTP URL解析失败: {}", ulrWithPath, e);
            throw new IllegalArgumentException("图片URL格式错误: " + ulrWithPath, e);
        }


        // ============ 4. 获取面位信息 ============
        Integer side = Optional.ofNullable(entity.getSide())
                .map(SIDE_MAP::get)
                .orElseThrow(() -> new IllegalArgumentException("无效的 side: " + entity.getSide()));


        // ============ 5. 构建下发消息 ============
        String sslMessage = ssl == 1 ? "https" : "http";

        ImageDistributionMessage imageDistributionMessage = ImageDistributionMessage.builder()
                .mac(cardBo.getMac())
                .cmd(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getCMD())
                .direction(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getDirection())
                .version("1.0")
                .cmd_id(entity.getCmdId())
                .host(host)
                .port(String.valueOf(port))
                .wfType(3)
                .side(side)
                .ssl(sslMessage)
                .type("bluetooth")
                .report_id(uuid)
                //这里是测试图片
                .path(path)
                .build();
        String jsonStr = JSON.toJSONString(imageDistributionMessage);



        String key = cardBo.getMac() + "-" + entity.getCmdId();

        nettyAppHandler.sendMsg(cardBo.getMac(), jsonStr, nettySendCallback);

        meetingMapper.updateReportId(uuid,entity.getCmdId());
        //放置一个redis 存储开头是mac_uuid 存储count message
        TaskSendMessageResend taskSendMessageResend = TaskSendMessageResend.builder()
                .message(jsonStr)
                .count(1)
                .mac(cardBo.getMac())
                .uuid(entity.getCmdId())
                .keyT(key)
                .build();
        String taskSendMessageResendJson = JSON.toJSONString(taskSendMessageResend);

        String keyT1 = RedisKey.TASK_SEND_MESSAGE + "_" + cardBo.getMac() + "_" + entity.getCmdId() + "_#######_" + taskSendMessageResendJson;
        redissonUtil1.deleteKeysByPattern(RedisKey.TASK_SEND_MESSAGE + "_" + cardBo.getMac()  + "*"); // 删除所有匹配前缀的key
        redissonUtil1.setRBucket(keyT1, 1, 2, TimeUnit.MINUTES);


        String keyT2 = RedisKey.IMAGE_DEVICE_COUNT + "_" + cardBo.getMac() + "_" + entity.getCmdId() + "#######";

        redissonUtil1.setRBucket(keyT2, 1, 2, TimeUnit.MINUTES);

        if (Boolean.FALSE.equals(nettySendCallback.getState())) {
            log.error("设备掉线");
            log.error("任务id{} 下发失败,原因:下发过程中设备{}不在线", entity.getCmdId(), cardBo.getMac());

            final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                    .meetingId(entity.getCmdId())
                    .cardMac(mac)
                    .updateTime(LocalDateTime.now())
                    .build();
            cardEntity.setStatus(CardRefreshStatusEnum.DEVICE_OUTLINE.getStatus());
            cardEntity.setCardMac(cardBo.getMac());
            meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
        }

        log.info("任务{} 已处理完毕", cmdId);
    }


    @Async("taskReSendThreadPool")
    public void sendMessage2DeviceWIFIWeb(OrderEntity entity, RefreshCardBo cardBo,String uuid) {

        String mac = cardBo.getMac();
        String cmdId = entity.getCmdId();
        //设置过期时间


        String cmdKeyT = RedisKey.CMD_RECEIVE + "_" + cardBo.getMac() + "_" + entity.getCmdId() + "#######";
       // deleteIfExists(cmdKeyT); // 先删除已存在的

        redissonUtil1.deleteKeysByPattern(RedisKey.CMD_RECEIVE + "_" + cardBo.getMac()+"*");
        redissonUtil1.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);


        log.info("进入发送, mac: {}, cmdId: {}", mac, cmdId);
        String keyT = entity.getCmdId();
        redissonUtil1.setRBucket(keyT + "######" + RedisKey.TASK_TIME_OUT, "1", 240, TimeUnit.SECONDS);


        // ============ 3. 解析图片URL（增强异常处理） ============
        String ulrWithPath = preBinPath + entity.getBinPath();
        String host, port, path;
        try {
            host = URLUtils.extractHost(ulrWithPath);
            port = String.valueOf(URLUtils.extractPort(ulrWithPath));
            path = URLUtils.extractPath(ulrWithPath);
        } catch (MalformedURLException e) {
            log.error("TFTP URL解析失败: {}", ulrWithPath, e);
            throw new IllegalArgumentException("图片URL格式错误: " + ulrWithPath, e);
        }


        // ============ 4. 获取面位信息 ============
        Integer side = Optional.ofNullable(entity.getSide())
                .map(SIDE_MAP::get)
                .orElseThrow(() -> new IllegalArgumentException("无效的 side: " + entity.getSide()));


        // ============ 5. 构建下发消息 ============
        String sslMessage = ssl == 1 ? "https" : "http";


        ImageDistributionMessage imageDistributionMessage = ImageDistributionMessage.builder()
                .mac(cardBo.getMac())
                .cmd(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getCMD())
                .direction(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getDirection())
                .version("1.0")
                .cmd_id(entity.getCmdId())
                .host(host)
                .port(String.valueOf(port))
                .wfType(3)
                .side(side)
                .ssl(sslMessage)
                .type("wifi")
                .report_id(uuid)
                //这里是测试图片
                .path(path)
                .build();
        String jsonStr = JSON.toJSONString(imageDistributionMessage);


        String key = cardBo.getMac() + "-" + entity.getCmdId();

        nettyAppHandler.sendMsg(cardBo.getMac(), jsonStr, nettySendCallback);
        log.error("更新report");
        doorplateFlushMapper.updateReportId(uuid,entity.getCmdId());
        //放置一个redis 存储开头是mac_uuid 存储count message
        TaskSendMessageResend taskSendMessageResend = TaskSendMessageResend.builder()
                .message(jsonStr)
                .count(1)
                .mac(cardBo.getMac())
                .uuid(entity.getCmdId())
                .keyT(key)
                .build();
        String taskSendMessageResendJson = JSON.toJSONString(taskSendMessageResend);

        String keyT1 = RedisKey.TASK_SEND_MESSAGE + "_" + cardBo.getMac() + "_" + entity.getCmdId() + "_#######_" + taskSendMessageResendJson;

        redissonUtil1.deleteKeysByPattern(RedisKey.TASK_SEND_MESSAGE + "_" + cardBo.getMac()  + "*"); // 删除所有匹配前缀的key
        redissonUtil1.setRBucket(keyT1, 1, 2, TimeUnit.MINUTES);


        String keyT2 = RedisKey.IMAGE_DEVICE_COUNT + "_" + cardBo.getMac() + "_" + entity.getCmdId() + "#######";

        redissonUtil1.setRBucket(keyT2, 1, 2, TimeUnit.MINUTES);

        if (Boolean.FALSE.equals(nettySendCallback.getState())) {
            log.error("设备掉线");
            log.error("任务id{} 下发失败,原因:下发过程中设备{}不在线", entity.getCmdId(), cardBo.getMac());
            doorplateflushDoorplatesMapper.updateFlushStatusByMac(mac, Integer.valueOf(cmdId), WifiDeviceFlushStatusEnum.DEVICE_OUTLINE.getCode());

        }

        log.info("任务{} 已处理完毕", cmdId);
    }


    void getDeviceOnline(List<String> macs) {
        for (String mac : macs) {
            if (mac != null && !nettyChannel.channelMap.containsKey(mac)) {
                // log.info(String.valueOf(nettyChannel.channelMap.containsKey(mac)));
                throw new BusinessException(ResultCode.DEVICE_NOT_ONLINE);
            }
        }
    }

//    private static boolean isAllDeviceMatchOta(List<WifiAndBluetoothDeviceEntity> deviceEntities,  UpgradePackageEntity otaEntity) {
//        return deviceEntities.stream()
//                .allMatch(device ->
//                        device.getFwType().equals(otaEntity.getFwType()) &&
//                                device.getEpdSize().equals(otaEntity.getType())
//                );
//    }


    public void otaDistributionTransactional(Integer otaId, List<String> macs) {


        List<WifiAndBluetoothDeviceEntity> deviceEntities = wifiAndBluetoothDeviceMapper.getDevicesByMacs(macs) ;


        UpgradePackageEntity otaEntity = upgragePackageMapper.selectById(otaId);
        if (otaEntity == null) {
            throw new BusinessException(ResultCode.OTA_FILE_NOT_EXISTS);
        }
//        if (!isAllDeviceMatchOta(deviceEntities,otaEntity)) {
//            throw new BusinessException(ResultCode.OTA_IS_MATCH_DEVICE);
//        }
        for (WifiAndBluetoothDeviceEntity device :deviceEntities) {
            sendOTAMessage2Device(device,otaEntity);
        }



    }






    @Async("taskReSendThreadPool")
    public void sendOTAMessage2Device(WifiAndBluetoothDeviceEntity device,UpgradePackageEntity otaEntity){


        String otaVersion = otaEntity.getVersion();
        Matcher m = VER_PATTERN.matcher(otaVersion);
        Matcher v = VER_PATTERN.matcher(device.getFwVersion());
        if(!m.matches() || !v.matches()){
            return;
        }
        String btVersion_f = m.group(1);
        String wifiVersion_f = m.group(2);
        int btVersion_f_int   = Integer.parseInt(btVersion_f);
        int wifiVersion_f_int = Integer.parseInt(wifiVersion_f);

        String btVersion_d =v.group(1);
        String wifiVersion_d=v.group(2);
        int btVersion_d_int   = Integer.parseInt(btVersion_d);
        int wifiVersion_d_int = Integer.parseInt(wifiVersion_d);

        log.info("蓝牙版本=" + btVersion_f + ", Wi-Fi版本=" + wifiVersion_f);

        UpgradeHistoryEntity historyEntity = UpgradeHistoryEntity.builder()
                .mac(device.getMac())
                .version(otaEntity.getVersion())
                .createTime(LocalDateTime.now())
                .status(UpgradeStatusEnum.UPGRADING.getCode())
                .upgradePackageId(otaEntity.getId())
                .build();
        log.info("进入发送");
        upgradeHistoryMapper.insert(historyEntity);
        Integer otaHistoryId=historyEntity.getId();

        UpgradeType type = UpgradeType.of(btVersion_f_int,
                btVersion_d_int,
                wifiVersion_f_int,
                wifiVersion_d_int);

        if (type == UpgradeType.NONE) return;   // 无升级直接结束

        // 1. 公共前置操作（删旧 key、写 120 s 过期）
        prepareRedis(device.getMac(), otaHistoryId);

        // 2. 根据类型发不同包
        switch (type) {
            case BOTH:      sendBoth(device, otaEntity, otaHistoryId);      break;
            case WIFI_ONLY: sendWifiOnly(device, otaEntity, otaHistoryId);  break;
            case BT_ONLY:   sendBtOnly(device, otaEntity, otaHistoryId);    break;
        }

//        //升级ota升级wifi
//        if(btVersion_f_int>btVersion_d_int && wifiVersion_f_int>wifiVersion_d_int){
//
//
//            //设置过期时间
//            String cmdKeyT = RedisKey.OTA_CMD_RECEIVE + "_" + device.getMac() + "_" + otaHistoryId + "#######";
//            //deleteIfExists(cmdKeyT); // 先删除已存在的
//            redissonUtil1.deleteKeysByPattern(RedisKey.OTA_CMD_RECEIVE + "_" + device.getMac()+"*");
//            redissonUtil.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);
//
//            String cmdKeyT1 = RedisKey.OTA_DEVICE_COUNT + "_" + device.getMac() + "_" + otaHistoryId + "#######";
//            redissonUtil.setRBucket(cmdKeyT1, 1, 120, TimeUnit.SECONDS);
//
//
//            List<String> ListOtaName= StringCommonUtils.covertFilename2List(otaEntity.getFileName());
//            String preBinPath1 = preBinPath.replace("/bin/","/upgrade/");
//            String ulrWithPath =preBinPath1 +ListOtaName.get(0);
//            String host, port, path;
//            try {
//                host = URLUtils.extractHost(ulrWithPath);
//                port = String.valueOf(URLUtils.extractPort(ulrWithPath));
//                path = URLUtils.extractPath(ulrWithPath);
//            } catch (MalformedURLException e) {
//                log.error("TFTP URL解析失败: {}", ulrWithPath, e);
//                throw new IllegalArgumentException("图片URL格式错误: " + ulrWithPath, e);
//            }
//
//
//            OtaDistributionMessage otaDistributionMessage = OtaDistributionMessage.builder()
//                    .mac(device.getMac())
//                    .cmd(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getCMD())
//                    .direction(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getDirection())
//                    .cmd_id(otaHistoryId.toString())
//                    .version("1.0")
//                    .host(host)
//                    .port(port)
//                    .currentNum(1)
//                    .totalNum(ListOtaName.size())
//                    .path(path)
//                    .ssl("http")
//                    .ota_device_version(otaEntity.getVersion())
//                    .build();
//
//
//
//            String jsonStr = JSON.toJSONString(otaDistributionMessage);
//            nettyAppHandler.sendMsg(device.getMac(), jsonStr, nettySendCallback);
//
//            String key = device.getMac() + "-" + otaHistoryId;
//            //nettyAppHandler.sendMsg(device.getMac(), jsonStr, nettySendCallback);
//            //放置一个redis 存储开头是mac_uuid 存储count message
//            TaskSendMessageResend taskSendMessageResend =TaskSendMessageResend.builder()
//                    .message(jsonStr)
//                    .count(1)
//                    .mac(device.getMac())
//                    .uuid(String.valueOf(otaHistoryId))
//                    .keyT(key)
//                    .build();
//            String  taskSendMessageResendJson= JSON.toJSONString(taskSendMessageResend);
//
//            String keyT1 = RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+device.getMac() + "_" +otaHistoryId+"_#######_"+taskSendMessageResendJson;
//            redissonUtil1.deleteKeysByPattern(RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+device.getMac() + "*"); // 删除所有匹配前缀的key
//            redissonUtil.setRBucket(keyT1, 1, 2, TimeUnit.MINUTES);
//            return;
//        }
//        //只升级wifi
//        if(btVersion_f_int<=btVersion_d_int && wifiVersion_f_int>wifiVersion_d_int){
//            //设置过期时间
//            String cmdKeyT = RedisKey.OTA_CMD_RECEIVE + "_" + device.getMac() + "_" + otaHistoryId + "#######";
//            //deleteIfExists(cmdKeyT); // 先删除已存在的
//            redissonUtil1.deleteKeysByPattern(RedisKey.OTA_CMD_RECEIVE + "_" + device.getMac()+"*");
//            redissonUtil.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);
//
//            String cmdKeyT1 = RedisKey.OTA_DEVICE_COUNT + "_" + device.getMac() + "_" + otaHistoryId + "#######";
//            redissonUtil.setRBucket(cmdKeyT1, 1, 120, TimeUnit.SECONDS);
//
//
//            List<String> ListOtaName= StringCommonUtils.covertFilename2List(otaEntity.getFileName());
//            String preBinPath1 = preBinPath.replace("/bin/","/upgrade/");
//            String ulrWithPath =preBinPath1 +ListOtaName.get(1);
//            String host, port, path;
//            try {
//                host = URLUtils.extractHost(ulrWithPath);
//                port = String.valueOf(URLUtils.extractPort(ulrWithPath));
//                path = URLUtils.extractPath(ulrWithPath);
//            } catch (MalformedURLException e) {
//                log.error("TFTP URL解析失败: {}", ulrWithPath, e);
//                throw new IllegalArgumentException("图片URL格式错误: " + ulrWithPath, e);
//            }
//
//
//            OtaDistributionMessage otaDistributionMessage = OtaDistributionMessage.builder()
//                    .mac(device.getMac())
//                    .cmd(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getCMD())
//                    .direction(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getDirection())
//                    .cmd_id(otaHistoryId.toString())
//                    .version("1.0")
//                    .host(host)
//                    .port(port)
//                    .currentNum(1)
//                    .totalNum(1)
//                    .path(path)
//                    .ssl("http")
//                    .ota_device_version(otaEntity.getVersion())
//                    .build();
//
//
//
//            String jsonStr = JSON.toJSONString(otaDistributionMessage);
//            nettyAppHandler.sendMsg(device.getMac(), jsonStr, nettySendCallback);
//
//            String key = device.getMac() + "-" + otaHistoryId;
//            //nettyAppHandler.sendMsg(device.getMac(), jsonStr, nettySendCallback);
//            //放置一个redis 存储开头是mac_uuid 存储count message
//            TaskSendMessageResend taskSendMessageResend =TaskSendMessageResend.builder()
//                    .message(jsonStr)
//                    .count(1)
//                    .mac(device.getMac())
//                    .uuid(String.valueOf(otaHistoryId))
//                    .keyT(key)
//                    .build();
//            String  taskSendMessageResendJson= JSON.toJSONString(taskSendMessageResend);
//
//            String keyT1 = RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+device.getMac() + "_" +otaHistoryId+"_#######_"+taskSendMessageResendJson;
//            redissonUtil1.deleteKeysByPattern(RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+device.getMac() + "*"); // 删除所有匹配前缀的key
//            redissonUtil.setRBucket(keyT1, 1, 2, TimeUnit.MINUTES);
//            return;
//        }
//        //升级蓝牙
//        if(btVersion_f_int>btVersion_d_int && wifiVersion_f_int<=wifiVersion_d_int){
//            //设置过期时间
//            String cmdKeyT = RedisKey.OTA_CMD_RECEIVE + "_" + device.getMac() + "_" + otaHistoryId + "#######";
//            //deleteIfExists(cmdKeyT); // 先删除已存在的
//            redissonUtil1.deleteKeysByPattern(RedisKey.OTA_CMD_RECEIVE + "_" + device.getMac()+"*");
//            redissonUtil.setRBucket(cmdKeyT, 1, 120, TimeUnit.SECONDS);
//
//            String cmdKeyT1 = RedisKey.OTA_DEVICE_COUNT + "_" + device.getMac() + "_" + otaHistoryId + "#######";
//            redissonUtil.setRBucket(cmdKeyT1, 1, 120, TimeUnit.SECONDS);
//
//
//            List<String> ListOtaName= StringCommonUtils.covertFilename2List(otaEntity.getFileName());
//            String preBinPath1 = preBinPath.replace("/bin/","/upgrade/");
//            String ulrWithPath =preBinPath1 +ListOtaName.get(0);
//            String host, port, path;
//            try {
//                host = URLUtils.extractHost(ulrWithPath);
//                port = String.valueOf(URLUtils.extractPort(ulrWithPath));
//                path = URLUtils.extractPath(ulrWithPath);
//            } catch (MalformedURLException e) {
//                log.error("TFTP URL解析失败: {}", ulrWithPath, e);
//                throw new IllegalArgumentException("图片URL格式错误: " + ulrWithPath, e);
//            }
//
//
//            OtaDistributionMessage otaDistributionMessage = OtaDistributionMessage.builder()
//                    .mac(device.getMac())
//                    .cmd(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getCMD())
//                    .direction(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getDirection())
//                    .cmd_id(otaHistoryId.toString())
//                    .version("1.0")
//                    .host(host)
//                    .port(port)
//                    .currentNum(1)
//                    .totalNum(1)
//                    .path(path)
//                    .ssl("http")
//                    .ota_device_version(otaEntity.getVersion())
//                    .build();
//
//
//
//            String jsonStr = JSON.toJSONString(otaDistributionMessage);
//            nettyAppHandler.sendMsg(device.getMac(), jsonStr, nettySendCallback);
//
//            String key = device.getMac() + "-" + otaHistoryId;
//            //nettyAppHandler.sendMsg(device.getMac(), jsonStr, nettySendCallback);
//            //放置一个redis 存储开头是mac_uuid 存储count message
//            TaskSendMessageResend taskSendMessageResend =TaskSendMessageResend.builder()
//                    .message(jsonStr)
//                    .count(1)
//                    .mac(device.getMac())
//                    .uuid(String.valueOf(otaHistoryId))
//                    .keyT(key)
//                    .build();
//            String  taskSendMessageResendJson= JSON.toJSONString(taskSendMessageResend);
//
//            String keyT1 = RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+device.getMac() + "_" +otaHistoryId+"_#######_"+taskSendMessageResendJson;
//            redissonUtil1.deleteKeysByPattern(RedisKey.OTA_TASK_SEND_MESSAGE+ "_"+device.getMac() + "*"); // 删除所有匹配前缀的key
//            redissonUtil.setRBucket(keyT1, 1, 2, TimeUnit.MINUTES);
//            return;
//        }







    }

    private void prepareRedis(String mac, Integer otaHistoryId) {
        String cmdKey   = RedisKey.OTA_CMD_RECEIVE   + "_" + mac + "_" + otaHistoryId + "#######";
        String countKey = RedisKey.OTA_DEVICE_COUNT  + "_" + mac + "_" + otaHistoryId + "#######";

        redissonUtil1.deleteKeysByPattern(RedisKey.OTA_CMD_RECEIVE + "_" + mac + "*");
        redissonUtil.setRBucket(cmdKey,   1, 120, TimeUnit.SECONDS);
        redissonUtil.setRBucket(countKey, 1, 120, TimeUnit.SECONDS);
    }

    private void sendBoth(WifiAndBluetoothDeviceEntity device, UpgradePackageEntity ota, Integer histId) {
        List<String> files = StringCommonUtils.covertFilename2List(ota.getFileName());
        String path0 = buildTftpPath(files.get(0));          // 蓝牙 bin
        String path1 = buildTftpPath(files.get(1));          // Wi-Fi bin
        // 先发蓝牙包（total=2）
        doSend(device, histId, path0, 1, 2, ota.getVersion());
    }
    private void sendWifiOnly(WifiAndBluetoothDeviceEntity device, UpgradePackageEntity ota, Integer histId) {
        List<String> files = StringCommonUtils.covertFilename2List(ota.getFileName());
        String path = buildTftpPath(files.get(1));           // 纯 Wi-Fi bin
        doSend(device, histId, path, 1, 1, ota.getVersion());
    }
    private void sendBtOnly(WifiAndBluetoothDeviceEntity device, UpgradePackageEntity ota, Integer histId) {
        List<String> files = StringCommonUtils.covertFilename2List(ota.getFileName());
        String path = buildTftpPath(files.get(0));           // 纯蓝牙 bin
        doSend(device, histId, path, 2, 2, ota.getVersion());
    }
    private void doSend(WifiAndBluetoothDeviceEntity device,
                        Integer histId,
                        String filePath,
                        int current,
                        int total,
                        String version) {

        TftpInfo info = parseTftp(filePath);   // 解析 host/port/path
        OtaDistributionMessage msg = OtaDistributionMessage.builder()
                .mac(device.getMac())
                .cmd(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getCMD())
                .direction(CmdMessageEnum.OTA_DISTRIBUTION_SEND.getDirection())
                .cmd_id(histId.toString())
                .version("1.0")
                .host(info.getHost())
                .port(info.getPort())
                .path(info.getPath())
                .currentNum(current)
                .totalNum(total)
                .ssl("http")
                .ota_device_version(version)
                .build();

        String json = JSON.toJSONString(msg);
        nettyAppHandler.sendMsg(device.getMac(), json, nettySendCallback);

        // 重发缓存
        String key  = device.getMac() + "-" + histId;
        TaskSendMessageResend task = TaskSendMessageResend.builder()
                .message(json)
                .count(1)
                .mac(device.getMac())
                .uuid(String.valueOf(histId))
                .keyT(key)
                .build();

        String taskKey = RedisKey.OTA_TASK_SEND_MESSAGE + "_" + key + "_#######_" + JSON.toJSONString(task);
        redissonUtil1.deleteKeysByPattern(RedisKey.OTA_TASK_SEND_MESSAGE + "_" + device.getMac() + "*");
        redissonUtil.setRBucket(taskKey, 1, 2, TimeUnit.MINUTES);
    }

    private String buildTftpPath(String fileName) {
        return preBinPath.replace("/bin/", "/upgrade/") + fileName;
    }

    private TftpInfo parseTftp(String url) {
        try {
            return new TftpInfo(
                    URLUtils.extractHost(url),
                    String.valueOf(URLUtils.extractPort(url)),
                    URLUtils.extractPath(url));
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("TFTP URL格式错误: " + url, e);
        }
    }


}
