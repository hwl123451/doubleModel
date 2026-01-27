package com.boe.epd.scp.infrastructure.config.redis;

import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;
import com.boe.epd.scp.device.broker.tcp.constant.TaskSendMessageResend;
import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;
import com.boe.epd.scp.repository.bo.conference.DoorplateFlushBo;
import com.boe.epd.scp.repository.bo.tcp.CmdTimeOutBO;
import com.boe.epd.scp.repository.entity.*;

import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceFlushStatusEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class KeyExpireListener extends KeyExpirationEventMessageListener {
    @Value("${cron.taskReSend}")
    String cron;

    @Resource
    private MeetingMapper meetingMapper;
    @Autowired
    private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

    public KeyExpireListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Resource
    NettyAppHandler nettyAppHandler;

    @Autowired
    private DoorplateFlushMapper doorplateFlushMapper;

    @Autowired
    private DoorplateMapper doorplateMapper;

    @Autowired
    private  UpgradeHistoryMapper upgradeHistoryMapper;

    @Override
    public void doHandleMessage(Message message) {
        byte[] body = message.getBody();

        //wifi任务过期状态更新
        extractUUID(new String(body));

        //处理命令未回复
        extractCmd(new String(body));

        extractOTACmd(new String(body));



        OTATaskResendCatch(new String(body));

        TaskResendCatch(new String(body));

        // 消息通道
        byte[] channel = message.getChannel();
        log.info("message = {}, channel = {}", new String(body), new String(channel));

    }




    public String extractUUID(String input) {
        // 1. 提取 cmdId
        String cmdId = parseCmdId(input);
        if (cmdId == null) return null;

        // 2. 先看会议侧
        List<MeetingCardsEntity> meetingList = meetingMapper.selectMeetingCardsByMeetingIds(cmdId);
        if (!meetingList.isEmpty()) {
            handleMeetingCards(meetingList, cmdId);
            return cmdId;
        }

        // 3. 再看门牌刷新侧（仅当 cmdId 是纯数字时才查表）
        if (cmdId.matches("\\d+")) {
            log.warn("不是当前项目的通知");
            List<DoorplateFlushDoorplatesEntity> flushList =
                    doorplateflushDoorplatesMapper.selectByDoorplateFlushId(Integer.valueOf(cmdId));
            if (flushList.isEmpty()) return cmdId;               // 两边都没数据 → 原样返回
            return handleFlushDevices(flushList) ? null : cmdId; // 存在成功则返回 null，否则返回 cmdId
        }

        // cmdId 不是数字，直接返回 cmdId（相当于门牌侧找不到）
        return cmdId;
    }

    /* ===================== 以下为 private 工具函数 ===================== */

    private String parseCmdId(String input) {
        Matcher m = Pattern.compile("(.*)######TASK_TIME_OUT").matcher(input);
        return m.find() ? m.group(1) : null;
    }

    private void handleMeetingCards(List<MeetingCardsEntity> list, String cmdId) {
        for (MeetingCardsEntity e : list) {
            String s = e.getStatus();
            if (CardRefreshStatusEnum.NG.getStatus().equals(s) ||
                    CardRefreshStatusEnum.START.getStatus().equals(s) ||
                    CardRefreshStatusEnum.RETRY.getStatus().equals(s) || CardRefreshStatusEnum.REFRESHING.getStatus().equals(s)) {

                meetingMapper.updateMeetingCardsByMeetingIdCardMac1(
                        MeetingCardsEntity.builder()
                                .meetingId(cmdId)
                                .cardMac(e.getCardMac())
                                .status(CardRefreshStatusEnum.NG.getStatus())
                                .updateTime(LocalDateTime.now())
                                .build());
            }
        }
    }

    private boolean handleFlushDevices(List<DoorplateFlushDoorplatesEntity> list) {
        boolean hasSuccess = false;
        for (DoorplateFlushDoorplatesEntity e : list) {
            if(e.getStatus().equals(WifiDeviceFlushStatusEnum.FAIL.getCode()) || e.getStatus().equals(WifiDeviceFlushStatusEnum.FLUSHING.getCode()) ||
              e.getStatus().equals(WifiDeviceFlushStatusEnum.WAIT.getCode())
            ){
                // 其它状态统一置失败
                doorplateflushDoorplatesMapper.updateStatus(e.getDoorplateFlushId(),
                        WifiDeviceFlushStatusEnum.FAIL.getCode(),
                        e.getDoorplateId());
            }
        }
        return hasSuccess;                  // true → 外层返回 null
    }


    public static boolean isValidInteger(String input) {
        // 正则表达式，匹配非负整数
        String regex = "^\\d+$";
        return Pattern.matches(regex, input);
    }

    public CmdTimeOutBO extractCmd(String input) {
        CmdTimeOutBO cmdTimeOutBO = new CmdTimeOutBO();
        String regex = RedisKey.CMD_RECEIVE + "_(.*?)_(.*?)#######";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            String mac = matcher.group(1);
            String uuid = matcher.group(2);
            cmdTimeOutBO.setMac(mac);
            cmdTimeOutBO.setUuid(uuid);

            if (cmdTimeOutBO.getMac() != null && !cmdTimeOutBO.getMac().equals("no_match") && cmdTimeOutBO.getUuid() != null) {
                MeetingEntity meetingEntity = meetingMapper.selectMeetingByPrimaryKey(cmdTimeOutBO.getUuid());

                if (meetingEntity == null) {
                    /* ---------- 新增：仅当 uuid 是纯数字时才走 DoorplateFlush 逻辑 ---------- */
                    if (cmdTimeOutBO.getUuid().matches("\\d+")) {
                        Integer flushId = Integer.valueOf(cmdTimeOutBO.getUuid());
                        DoorplateFlushBo doorplateFlushEntity = doorplateFlushMapper.selectById(flushId);
                        if (doorplateFlushEntity != null) {
                            DoorplateEntity doorplateEntity = doorplateMapper.selectByMac(mac);
                            if (doorplateEntity == null) {
                                return null;
                            }

                            DoorplateFlushDoorplatesEntity flushDevices = doorplateflushDoorplatesMapper.selectByDoorplateFlushId1(flushId, doorplateEntity.getId());
                            if (flushDevices == null) {          // 防止 NPE
                                return cmdTimeOutBO;
                            }

                            if (flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.SUCCESS.getCode())) {
                                return cmdTimeOutBO;
                            }

                            if (flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.FLUSHING.getCode())
                                    || flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.FAIL.getCode())
                                    || flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.WAIT.getCode())) {
                                doorplateflushDoorplatesMapper.updateStatus(flushId, WifiDeviceFlushStatusEnum.CMD_NOT_RECEIVE.getCode(), flushDevices.getDoorplateId());
                            }
                        }
                    }
                    /* ---------- 非数字 uuid 直接落到此处 ---------- */
                    return cmdTimeOutBO;
                }

                /* 原 MeetingCards 分支保持不变 */
                MeetingCardsEntity meetingCardsEntity = meetingMapper.selectMeetingCardsByMeetingIdsAndMac(cmdTimeOutBO.getUuid(), cmdTimeOutBO.getMac());
                if (meetingCardsEntity == null) {
                    return cmdTimeOutBO;
                }

                if (meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.REFRESHING.getStatus())
                        || meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.NG.getStatus())
                        || meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.START.getStatus())
                        || meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.RETRY.getStatus())) {

                    final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                            .meetingId(cmdTimeOutBO.getUuid())
                            .cardMac(meetingCardsEntity.getCardMac())
                            .updateTime(LocalDateTime.now())
                            .build();
                    cardEntity.setStatus(CardRefreshStatusEnum.CMD_NOT_RECEIVE.getStatus());
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac1(cardEntity);
                }
                return cmdTimeOutBO;
            } else {
                cmdTimeOutBO.setMac("no_match");
                return cmdTimeOutBO;
            }
        }
        return cmdTimeOutBO;
    }









    public void extractOTACmd(String input) {
        CmdTimeOutBO cmdTimeOutBO = new CmdTimeOutBO();
        String regex = RedisKey.OTA_CMD_RECEIVE+"_(.*?)_(.*?)#######";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            String mac = matcher.group(1);
            String uuid = matcher.group(2);
            cmdTimeOutBO.setMac(mac);
            cmdTimeOutBO.setUuid(uuid);
        }

    }

    public void OTATaskResendCatch(String input) {
        String prefix = RedisKey.OTA_TASK_SEND_MESSAGE;
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix));
        Matcher matcher = pattern.matcher(input);


        if (matcher.find()) {
            String[] parts = input.split("_#######_");
            String jsonPart = parts[1].replace("'", "\"");
            Gson gson = new Gson();
            TaskSendMessageResend taskSendMessageResend = gson.fromJson(jsonPart, TaskSendMessageResend.class);
            String uuidInDb = upgradeHistoryMapper.selectUUIDNewInDb(taskSendMessageResend.getMac());
            //判断是否是最新的uuid
            if( !uuidInDb.equals(taskSendMessageResend.getUuid())){
                return;
            }

            Integer finishState =upgradeHistoryMapper.selectCmdReceiveByMacAndCmdId(taskSendMessageResend.getMac(), taskSendMessageResend.getUuid());

            if(finishState==0){
                nettyAppHandler.createDynamicTaskOTA(taskSendMessageResend.getKeyT(), cron, taskSendMessageResend.getMessage(), taskSendMessageResend.getMac(), taskSendMessageResend.getUuid());
            }
        }
    }

    //重发监听
    //调试keyT
    public void TaskResendCatch(String input) {
        String prefix = RedisKey.TASK_SEND_MESSAGE;
        Pattern pattern = Pattern.compile("^" + Pattern.quote(prefix));
        Matcher matcher = pattern.matcher(input);


        if (matcher.find()) {
            String[] parts = input.split("_#######_");
            String jsonPart = parts[1].replace("'", "\"");
            Gson gson = new Gson();
            TaskSendMessageResend taskSendMessageResend = gson.fromJson(jsonPart, TaskSendMessageResend.class);
            String uuidInDb =meetingMapper.selectUUIDNewInDb(taskSendMessageResend.getMac());
            //判断是否是最新的uuid
            if(uuidInDb==null){
                return;
            }
            //判断最新任务机制才会往下走
            if( !uuidInDb.equals(taskSendMessageResend.getUuid())){
                DoorplateEntity doorplateEntity = doorplateMapper.selectByMac(taskSendMessageResend.getMac());
                if(doorplateEntity==null){
                    return;
                }
                String uuid1Indb = doorplateflushDoorplatesMapper.selectUUIDNewInDb(doorplateEntity.getId());
                if(!uuid1Indb.equals(taskSendMessageResend.getUuid())){
                    return;
                }
                DoorplateFlushDoorplatesEntity flushDevices = doorplateflushDoorplatesMapper.selectByDoorplateFlushId1(Integer.valueOf(uuid1Indb),doorplateEntity.getId());
                if(flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.WAIT.getCode())
                        || flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.FAIL.getCode())
                        || flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.FLUSHING.getCode())
                        || flushDevices.getStatus().equals(WifiDeviceFlushStatusEnum.CMD_NOT_RECEIVE.getCode())

                ) {
                    nettyAppHandler.createDynamicTask(taskSendMessageResend.getKeyT(), cron, taskSendMessageResend.getMessage(), taskSendMessageResend.getMac(), taskSendMessageResend.getUuid());
                }

                return;
            }
            MeetingCardsEntity meetingCardsEntity = meetingMapper.selectMeetingCardsByMeetingIdsAndMac(taskSendMessageResend.getUuid(), taskSendMessageResend.getMac());
            if(meetingCardsEntity!=null&&meetingCardsEntity.getStatus()!=null){
                if(meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.START.getStatus())
                        ||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.NG.getStatus())
                        ||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.REFRESHING.getStatus())
                        ||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.RETRY.getStatus())
                        ||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.DEVICE_OUTLINE.getStatus())
                        ||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.CMD_NOT_RECEIVE)
                ){

                    nettyAppHandler.createDynamicTask(taskSendMessageResend.getKeyT(), cron, taskSendMessageResend.getMessage(), taskSendMessageResend.getMac(), taskSendMessageResend.getUuid());
                }
            }

        }
    }
}
