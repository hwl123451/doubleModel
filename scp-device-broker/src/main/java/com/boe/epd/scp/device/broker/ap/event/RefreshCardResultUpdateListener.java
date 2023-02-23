package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.ap.RefreshCardPictureResultExtend;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.repository.entity.ConferenceCardsFlushEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomCardsFlushEntity;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.ConferenceCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import com.boe.epd.scp.repository.qo.MeetingCardsQo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class RefreshCardResultUpdateListener implements RefreshCardResultEventListener<RefreshCardResultEvent> {

    private final MeetingMapper meetingMapper;
    private final ConferenceCardsFlushMapper conferenceCardsFlushMapper;
    private final ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper;

    public RefreshCardResultUpdateListener(MeetingMapper meetingMapper,
                                           ConferenceCardsFlushMapper conferenceCardsFlushMapper,
                                           ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper) {
        this.meetingMapper = meetingMapper;
        this.conferenceCardsFlushMapper = conferenceCardsFlushMapper;
        this.conferenceRoomCardsFlushMapper = conferenceRoomCardsFlushMapper;
    }

    @Override
    public void onEvent(RefreshCardResultEvent event) {
        @SuppressWarnings("rawtypes") ApUplinkMessageObject apUplinkMessageObject = event.getApUplinkMessageObject();
        if (apUplinkMessageObject == null) {
            log.warn("Report event not contains message object");
            return;
        }
        Object extendObj = apUplinkMessageObject.getExtend();
        if (!(extendObj instanceof RefreshCardPictureResultExtend)) {
            log.warn("Listener not support extend : " + extendObj.getClass().getName());
            return;
        }
        RefreshCardPictureResultExtend extend = (RefreshCardPictureResultExtend) extendObj;
        //ser id : channel-side-timestamp
        String serId = apUplinkMessageObject.getMessageId();
        if (MessageUtils.isValidRefreshCardMessageSerId(serId, false)) {
            log.warn("Not refresh cards event : " + StringUtils.trimToEmpty(serId) + ", event canceled");
            return;
        }

        RefreshCardResultType type = event.getType();

        String cardMac = MacUtils.format(extend.getCardMac(), false, " ");
        if (serId.startsWith("r")) {
            //update meeting_cards
            rSerUpdate(serId, cardMac, type);
        } else if (serId.startsWith("sc")) {
            //update conference_cards_flush
            scSerUpdate(serId, cardMac, type);
        } else if (serId.startsWith("sd")) {
            //update conferenceroom_cards_flush
            sdSerUpdate(serId, cardMac, type);
        } else {
            log.warn("Cannot retry, serId : " + serId);
        }
    }

    private void rSerUpdate(String serId, String cardMac, RefreshCardResultType type) {
        MeetingCardsQo qo = MeetingCardsQo.builder()
                .serId(serId)
                .cardMac(cardMac)
                .build();
        MeetingCardsEntity entity = meetingMapper.selectByCardMacSerId(qo);
        if (entity == null) {
            log.warn("Not found meeting cards, ser id : " + serId + ", card mac : " + cardMac);
            return;
        }
        String[] infos = serId.split("-");
        if (type == RefreshCardResultType.OK) {
            entity.setStatus(CardRefreshStatusEnum.OK.getStatus() + "-" + infos[1].toLowerCase());
        } else {
            entity.setStatus(CardRefreshStatusEnum.NG.getStatus() + "-" + infos[1].toLowerCase());
        }

        entity.setUpdateTime(LocalDateTime.now());
        meetingMapper.updateMeetingCardsStatusByCardMacSerId(entity);
        meetingMapper.updateMeetingCardsCountByMeetingId(entity.getMeetingId());
        log.info("Refresh card picture : " + entity.getCardMac() + ", ser id : " + serId);
    }

    private void scSerUpdate(String serId, String cardMac, RefreshCardResultType type) {
        ConferenceCardsFlushEntity entity = conferenceCardsFlushMapper.selectByCardMacSerId(cardMac, serId);
        if (entity == null) {
            log.warn("Not found conference cards, ser id : " + serId + ", card mac : " + cardMac);
            return;
        }
        String[] infos = serId.split("-");
        if (type == RefreshCardResultType.OK) {
            entity.setStatus(CardRefreshStatusEnum.OK.getStatus() + "-" + infos[1].toLowerCase());
        } else {
            entity.setStatus(CardRefreshStatusEnum.NG.getStatus() + "-" + infos[1].toLowerCase());
        }
        entity.setUpdateTime(LocalDateTime.now());
        conferenceCardsFlushMapper.updateStatusByCardMacSerId(entity);
        log.info("Refresh conference card picture : " + cardMac + ", ser id : " + serId);
    }

    private void sdSerUpdate(String serId, String cardMac, RefreshCardResultType type) {
        ConferenceRoomCardsFlushEntity entity = conferenceRoomCardsFlushMapper.selectByCardMacSerId(cardMac, serId);
        if (entity == null) {
            log.warn("Not found conference card doorplates, ser id : " + serId + ", card mac : " + cardMac);
            return;
        }
        String[] infos = serId.split("-");
        if (type == RefreshCardResultType.OK) {
            entity.setStatus(CardRefreshStatusEnum.OK.getStatus() + "-" + infos[1].toLowerCase());
        } else {
            entity.setStatus(CardRefreshStatusEnum.NG.getStatus() + "-" + infos[1].toLowerCase());
        }
        entity.setUpdateTime(LocalDateTime.now());
        conferenceRoomCardsFlushMapper.updateStatusByCardMacSerId(entity);
        log.info("Refresh conference card doorplates picture : " + cardMac + ", ser id : " + serId);
    }
}
