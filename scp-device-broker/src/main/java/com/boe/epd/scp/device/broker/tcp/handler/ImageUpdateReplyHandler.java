package com.boe.epd.scp.device.broker.tcp.handler;

import com.alibaba.fastjson.JSON;


import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;

import com.boe.epd.scp.device.broker.tcp.NettySendCallback;

import com.boe.epd.scp.device.broker.tcp.comconfig.CmdMessageEnum;
import com.boe.epd.scp.device.broker.tcp.constant.DeviceReplyMessageResultEnum;
import com.boe.epd.scp.device.broker.tcp.message.down.ImageDistributionMessage;
import com.boe.epd.scp.device.broker.tcp.message.up.reply.ImageUpdateReply;
//import com.boe.signage.repository.entity.DeviceEntity;
//import com.boe.signage.repository.entity.TaskEntity;
//import com.boe.signage.repository.entity.TaskMergeDeviceEntity;
//import com.boe.signage.repository.mapper.DeviceMapper;
//import com.boe.signage.repository.mapper.TaskMapper;
//import com.boe.signage.repository.mapper.TaskMergeDeviceMapper;
//import com.boe.signage.repository.mapper.TaskMergeTemplateMapper;


import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;
import com.boe.epd.scp.device.broker.tcp.redis.RedissonUtil;


import com.boe.epd.scp.device.broker.tcp.task.TaskSchedulerData;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.DoorplateFlushEntity;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.entity.MeetingEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceFlushStatusEnum;
import com.boe.epd.scp.repository.mapper.DoorplateFlushMapper;
import com.boe.epd.scp.repository.mapper.DoorplateflushDoorplatesMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import com.boe.epd.scp.repository.mapper.WifiAndBluetoothDeviceMapper;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RLock;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;


/**
 * @author 10064858
 * @date 2024/11/11 15:43
 */
@Slf4j
public class ImageUpdateReplyHandler extends SignageNettyHandler {
    static final String PICTURE_PATH = "/file/bin/";
    private static final String MAC_PATTERN = "^(([0-9a-fA-F]{2} ){5})([0-9a-fA-F]{2})$";
    private final NettyAppHandler nettyAppHandler;
//    private final DeviceMapper deviceMapper;
//    private final TaskMapper taskMapper;
//    private final TaskMergeDeviceMapper taskMergeDeviceMapper;
//    private final TaskMergeTemplateMapper taskMergeTemplateMapper;
    private final RedissonUtil redissonUtil;

    private final WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;

    private final MeetingMapper meetingMapper;


    private final TaskSchedulerData taskSchedulerData;

    private final String host;

    private final String port;

    private final String sslm;
    private  final  String cron;

    private final NettySendCallback nettySendCallback;


    private final DoorplateFlushMapper doorplateFlushMapper;

    private final DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

    public ImageUpdateReplyHandler(NettyAppHandler nettyAppHandler, RedissonUtil redissonUtil,
                                    TaskSchedulerData taskSchedulerData, String host, String port, String sslm,
                                   String cron, NettySendCallback nettySendCallback,WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper,
                                   MeetingMapper meetingMapper,DoorplateFlushMapper doorplateFlushMapper,DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper
    ) {
        this.nettyAppHandler = nettyAppHandler;

        this.redissonUtil = redissonUtil;
        this.doorplateflushDoorplatesMapper=doorplateflushDoorplatesMapper;
        this.doorplateFlushMapper=doorplateFlushMapper;
        this.meetingMapper=meetingMapper;
        this.wifiAndBluetoothDeviceMapper=wifiAndBluetoothDeviceMapper;
        this.taskSchedulerData=taskSchedulerData;
        this.host=host;
        this.port=port;
        this.sslm=sslm;
        this.cron=cron;
        this.nettySendCallback=nettySendCallback;
    }

    private static final Map<String, Integer> SIDE_MAP = Map.of(
            "ab", 1,
            "a", 2,
            "b", 3

    );

//    private static void deleteIfExists(String key) {
//        try {
//            if (Boolean.TRUE.equals(redissonUtil.isExist(key))) {
//                log.warn("删除已存在的Redis key: {}", key);
//                redissonUtil1.deleteRBucket(key);
//            }
//        } catch (Exception e) {
//            log.error("删除key失败: {}", key, e);
//        }
//    }

    private static  String getKeysByValue(int value) {
        String key = null;
        for (Map.Entry<String, Integer> entry : SIDE_MAP.entrySet()) {
            if (entry.getValue().equals(value)) {

                key=entry.getKey();
                break;
            }
        }
        return key;
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(ChannelHandlerContext ctx, Object msg) {
        ImageUpdateReply imageUpdateReply = JSON.parseObject(msg.toString(), ImageUpdateReply.class);
        LocalDateTime now = LocalDateTime.now();
        String mac = imageUpdateReply.getMac();

        log.info("进入");
        if (!StringUtils.hasText(mac) || !mac.matches(MAC_PATTERN)) {
            log.warn("设备mac不合法：{}", mac);
        }

        if(imageUpdateReply.getType()!=null&&imageUpdateReply.getType().equals("bluetooth")){
            log.error("进入blue任务");
            Boolean state = wifiAndBluetoothDeviceMapper.exists(imageUpdateReply.getMac());
            if (!state) {
                return;
            }

            MeetingEntity meetingEntity = meetingMapper.selectMeetingByPrimaryKey(imageUpdateReply.getCmd_id());
            if(imageUpdateReply.getReport_id()==null||!meetingEntity.getReportId().equals(imageUpdateReply.getReport_id())){
                return;
            }


            if(imageUpdateReply.getCmdReceiveOK()!=null){
                final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                        .meetingId(imageUpdateReply.getCmd_id())
                        .updateTime(LocalDateTime.now())
                        .build();
                cardEntity.setStatus(CardRefreshStatusEnum.REFRESHING.getStatus());
                cardEntity.setCardMac(imageUpdateReply.getMac());
                meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                taskSchedulerData.cancelTask(imageUpdateReply.getMac()+"-"+imageUpdateReply.getCmd_id());
                String keyForDelete = RedisKey.TASK_SEND_MESSAGE + "_" + mac + "_" + imageUpdateReply.getCmd_id()+"_"+ "*";
                long deleted =  redissonUtil.deleteKeysByPattern(keyForDelete);
                if(deleted>0){
                    log.error("取消成功"+mac);
                }else {
                    log.error("取消失败"+mac);
                }

                return;
            }

//            if(receive_BUSY(imageUpdateReply)){
//                return;
//            }

            if(imageUpdateReply.getResult().equals(DeviceReplyMessageResultEnum.PICTURE_UPDATE_OK.getCodeName())){
                Integer side = imageUpdateReply.getFlash_side();
                String sideName = getKeysByValue(side);


                final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                        .meetingId(imageUpdateReply.getCmd_id())
                        .updateTime(LocalDateTime.now())
                        .build();
                cardEntity.setStatus(CardRefreshStatusEnum.OK.getStatus()+"-"+sideName);
                cardEntity.setCardMac(imageUpdateReply.getMac());
                meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                meetingMapper.updateMeetingCardsCountTimeByMeetingId(imageUpdateReply.getCmd_id(),now);


            } else {
                if(Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.DEVICE_OUTLINE.getCodeName())
                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.PICTURE_BIN_ERROR.getCodeName())
                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.HTTP_DOWNLOAD_SIZE_ERROR.getCodeName())
                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.PICTURE_HTTP_TIME_OUT.getCodeName()))
                {
                    String binName  =MacUtils.format(imageUpdateReply.getMac(), true, "") + ".bin";
                    ImageDistributionMessage imageDistributionMessage = ImageDistributionMessage.builder()
                            .mac(mac)
                            .cmd(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getCMD())
                            .direction(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getDirection())
                            .version("1.0")
                            .cmd_id(imageUpdateReply.getCmd_id())
                            .host(host)
                            .port(port)
                            .side(1)
                            .type("bluetooth")
                            .ssl(sslm)
                            //这里是测试图片
                            .path(PICTURE_PATH + binName)
                            .build();
                    String jsonStr = JSON.toJSONString(imageDistributionMessage);
                    log.info("设备{}回复:  {}",mac,jsonStr);
                    nettyAppHandler.sendMsg(mac, jsonStr, nettySendCallback);
                    final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                            .meetingId(imageUpdateReply.getCmd_id())
                            .updateTime(LocalDateTime.now())
                            .build();
                    cardEntity.setStatus(CardRefreshStatusEnum.RETRY.getStatus());
                    cardEntity.setCardMac(imageUpdateReply.getMac());
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);

                }else {
                    final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                            .meetingId(imageUpdateReply.getCmd_id())
                            .updateTime(LocalDateTime.now())
                            .build();
                    cardEntity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                    cardEntity.setCardMac(imageUpdateReply.getMac());
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                    meetingMapper.updateMeetingCardsCountTimeByMeetingId(imageUpdateReply.getCmd_id(),now);
                }
            }
        }else  if(imageUpdateReply.getType()!=null&&imageUpdateReply.getType().equals("wifi")) {
            Boolean state = wifiAndBluetoothDeviceMapper.exists(imageUpdateReply.getMac());
            if (!state) {
                return;
            }
            log.error("进入wifi任务");



            DoorplateFlushEntity doorplateEntity = doorplateFlushMapper.selectTemplateById(Integer.valueOf(imageUpdateReply.getCmd_id()));
            if(imageUpdateReply.getReport_id()==null||!doorplateEntity.getReportId().equals(imageUpdateReply.getReport_id())){
                return;
            }

            if(imageUpdateReply.getCmdReceiveOK()!=null){
                doorplateflushDoorplatesMapper.updateFlushStatusByMac(mac, Integer.valueOf(imageUpdateReply.getCmd_id()), WifiDeviceFlushStatusEnum.FLUSHING.getCode());
                taskSchedulerData.cancelTask(imageUpdateReply.getMac()+"-"+imageUpdateReply.getCmd_id());
                String keyForDelete = RedisKey.TASK_SEND_MESSAGE + "_" + mac + "_" + imageUpdateReply.getCmd_id()+"_"+ "*";
                long deleted =  redissonUtil.deleteKeysByPattern(RedisKey.TASK_SEND_MESSAGE + "_" + mac + "_" + imageUpdateReply.getCmd_id()+"_"+ "*");
                if(deleted>0){
                    log.error("取消成功"+mac);
                }else {
                    log.error("取消失败"+mac);
                }

                return;
            }
//            if(receive_BUSY(imageUpdateReply)){
//                return;
//            }

            if(imageUpdateReply.getResult().equals(DeviceReplyMessageResultEnum.PICTURE_UPDATE_OK.getCodeName())){

                doorplateflushDoorplatesMapper.updateFlushStatusByMac(mac, Integer.valueOf(imageUpdateReply.getCmd_id()), WifiDeviceFlushStatusEnum.SUCCESS.getCode());
                //meetingMapper.updateMeetingCardsCountTimeByMeetingId(imageUpdateReply.getCmd_id(),now);
                doorplateFlushMapper.updateCardsAndOkCards(Integer.valueOf(imageUpdateReply.getCmd_id()));

            } else {
                if(Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.DEVICE_OUTLINE.getCodeName())
                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.PICTURE_BIN_ERROR.getCodeName())
                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.HTTP_DOWNLOAD_SIZE_ERROR.getCodeName())
                        || Objects.equals(String.valueOf(imageUpdateReply.getResult()),DeviceReplyMessageResultEnum.PICTURE_HTTP_TIME_OUT.getCodeName()))
                {
                    String binName ="WIFI_"+MacUtils.format(mac, true, "") + ".bin";
                    ImageDistributionMessage imageDistributionMessage = ImageDistributionMessage.builder()
                            .mac(mac)
                            .cmd(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getCMD())
                            .direction(CmdMessageEnum.IMAGE_DISTRIBUTION_SEND.getDirection())
                            .version("1.0")
                            .cmd_id(imageUpdateReply.getCmd_id())
                            .host(host)
                            .port(port)
                            .side(1)
                            .ssl(sslm)
                            .type("wifi")
                            //这里是测试图片
                            .path(PICTURE_PATH + binName)
                            .build();
                    String jsonStr = JSON.toJSONString(imageDistributionMessage);
                    log.info("设备{}回复:  {}",mac,jsonStr);
                    nettyAppHandler.sendMsg(mac, jsonStr, nettySendCallback);



                    doorplateflushDoorplatesMapper.updateFlushStatusByMac(mac, Integer.valueOf(imageUpdateReply.getCmd_id()), WifiDeviceFlushStatusEnum.FLUSHING.getCode());

                }else {

                    doorplateflushDoorplatesMapper.updateFlushStatusByMac(mac, Integer.valueOf(imageUpdateReply.getCmd_id()), WifiDeviceFlushStatusEnum.FAIL.getCode());
                    //meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                    doorplateFlushMapper.updateCardsAndOkCards(Integer.valueOf(imageUpdateReply.getCmd_id()));
                }
            }


        }


    }

//    private boolean receive_BUSY(ImageUpdateReply reply){
//        String cmdKeyT = RedisKey.IMAGE_DEVICE_COUNT + "_" + reply.getMac() + "_" + reply.getCmd_id() + "#######";
//
//
//        log.error("c"+cmdKeyT);
//        RBucket<Integer> bucket = redissonUtil.getRBucket(cmdKeyT);
//
//        Integer count =bucket.get();
//        if(count!=null){
//            if(count>=10){
//                redissonUtil.setRBucket(cmdKeyT, count, 4, TimeUnit.MINUTES);
//                return true;
//            }else {
//                count++;
//            }
//            redissonUtil.setRBucket(cmdKeyT, count, 4, TimeUnit.MINUTES);
//            return false;
//        }else {
//            log.info("未进入");
//            return true;
//        }
//
//    }


}
