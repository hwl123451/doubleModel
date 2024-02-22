package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.repository.entity.ConferenceCardsFlushEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomCardsFlushEntity;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.ConferenceCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class RefreshCardResponseListener implements RefreshCardResultEventListener<RefreshCardResultEvent> {

    private final MeetingMapper meetingMapper;
    private final ConferenceCardsFlushMapper conferenceCardsFlushMapper;
    private final ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper;

    public RefreshCardResponseListener(MeetingMapper meetingMapper,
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
        //ser id : channel-side-timestamp
        String serId = apUplinkMessageObject.getMessageId();
        if (MessageUtils.isValidRefreshCardMessageSerId(serId, false)) {
            log.warn("Not refresh cards event : " + StringUtils.trimToEmpty(serId) + ", event canceled");
            return;
        }
        if (serId.startsWith("r")) {
            //update meeting_cards
            rSerUpdate(serId);
        } else if (serId.startsWith("sc")) {
            //update conference_cards_flush
            scSerUpdate(serId);
        } else if (serId.startsWith("sd")) {
            //update conferenceroom_cards_flush
            sdSerUpdate(serId);
        } else {
            log.warn("Cannot retry, serId : " + serId);
        }
    }

    private void rSerUpdate(String serId) {
        MeetingCardsEntity entity = MeetingCardsEntity.builder()
                .serId(serId)
                .status(CardRefreshStatusEnum.REFRESHING.getStatus())
                .updateTime(LocalDateTime.now())
                .build();
        meetingMapper.updateMeetingCardsStatusBySerId(entity, CardRefreshStatusEnum.START.getStatus());
    }

    private void scSerUpdate(String serId) {
        ConferenceCardsFlushEntity entity = ConferenceCardsFlushEntity.builder()
                .serId(serId)
                .status(CardRefreshStatusEnum.REFRESHING.getStatus())
                .updateTime(LocalDateTime.now())
                .build();
        conferenceCardsFlushMapper.updateStatusBySerId(entity);
    }

    private void sdSerUpdate(String serId) {
        ConferenceRoomCardsFlushEntity entity = ConferenceRoomCardsFlushEntity.builder()
                .serId(serId)
                .status(CardRefreshStatusEnum.REFRESHING.getStatus())
                .updateTime(LocalDateTime.now())
                .build();
        conferenceRoomCardsFlushMapper.updateStatusBySerId(entity);
    }
}
