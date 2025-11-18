package com.boe.epd.scp.infrastructure.config.redis;

import com.boe.epd.scp.device.broker.tcp.NettyAppHandler;
import com.boe.epd.scp.device.broker.tcp.constant.TaskSendMessageResend;
import com.boe.epd.scp.device.broker.tcp.redis.RedisKey;
import com.boe.epd.scp.repository.bo.tcp.CmdTimeOutBO;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;

import com.boe.epd.scp.repository.entity.MeetingEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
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

    public KeyExpireListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    @Resource
    NettyAppHandler nettyAppHandler;

    @Override
    public void doHandleMessage(Message message) {
        byte[] body = message.getBody();

        //wifi任务过期状态更新
        extractUUID(new String(body));

        //处理命令未回复
        extractCmd(new String(body));


        TaskResendCatch(new String(body));

        // 消息通道
        byte[] channel = message.getChannel();
        log.info("message = {}, channel = {}", new String(body), new String(channel));

    }

    public String extractUUID(String input) {
        // 定义正则表达式，匹配 "######TASK_TIME_OUT" 前面的内容
        String regex = "(.*)######TASK_TIME_OUT";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        if (matcher.matches()) {
            // 提取匹配到的 UUID
            String cmdId = matcher.group(1);
            if (cmdId != null) {

                List<MeetingCardsEntity> meetingCardsEntities = meetingMapper.selectMeetingCardsByMeetingIds(cmdId);
                if(meetingCardsEntities.isEmpty()){
                    return matcher.group(1);
                }
                for(MeetingCardsEntity meetingCardsEntity: meetingCardsEntities){
                    if(meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.NG.getStatus()) || meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.START.getStatus()) ||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.RETRY.getStatus())){
                        final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                                .meetingId(cmdId)
                                .updateTime(LocalDateTime.now())
                                .build();
                        cardEntity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                        meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                    }
                }
            }
            return matcher.group(1);
        } else {
            // 如果不匹配，返回 null 或跳过
            return null;
        }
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
                    return cmdTimeOutBO;
                }
                MeetingCardsEntity meetingCardsEntity = meetingMapper.selectMeetingCardsByMeetingIdsAndMac(cmdTimeOutBO.getUuid(), cmdTimeOutBO.getMac());
                if (meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.NG.getStatus()) || meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.START.getStatus()) || meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.RETRY.getStatus())) {
                    final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                            .meetingId(cmdTimeOutBO.getUuid())
                            .updateTime(LocalDateTime.now())
                            .build();
                    cardEntity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                }

                return cmdTimeOutBO;
            } else {
                cmdTimeOutBO.setMac("no_match");
                return cmdTimeOutBO;
            }

        }
        return cmdTimeOutBO;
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
                return;
            }
            MeetingCardsEntity meetingCardsEntity = meetingMapper.selectMeetingCardsByMeetingIdsAndMac(taskSendMessageResend.getUuid(), taskSendMessageResend.getMac());
            if(meetingCardsEntity!=null&&meetingCardsEntity.getStatus()!=null){
                if(meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.START.getStatus())||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.NG.getStatus())||meetingCardsEntity.getStatus().equals(CardRefreshStatusEnum.RETRY)){

                    nettyAppHandler.createDynamicTask(taskSendMessageResend.getKeyT(), cron, taskSendMessageResend.getMessage(), taskSendMessageResend.getMac(), taskSendMessageResend.getUuid());
                }
            }

        }
    }
}
