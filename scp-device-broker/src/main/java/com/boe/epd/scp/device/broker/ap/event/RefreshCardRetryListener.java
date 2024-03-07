package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.Constants;
import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.ap.RefreshCardPictureResultExtend;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.ConferenceCardsFlushEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomCardsFlushEntity;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.ConferenceCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import com.boe.epd.scp.repository.mapper.TemplateTypeMapper;
import com.boe.epd.scp.repository.qo.MeetingCardsQo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class RefreshCardRetryListener implements RefreshCardResultEventListener<RefreshCardResultEvent> {

    private final ApBroker apBroker;
    private final MeetingMapper meetingMapper;
    private final ConferenceCardsFlushMapper conferenceCardsFlushMapper;
    private final ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper;
    private final TemplateTypeMapper templateTypeMapper;

    public RefreshCardRetryListener(ApBroker apBroker,
                                    MeetingMapper meetingMapper,
                                    ConferenceCardsFlushMapper conferenceCardsFlushMapper,
                                    ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper,
                                    TemplateTypeMapper templateTypeMapper) {
        this.apBroker = apBroker;
        this.meetingMapper = meetingMapper;
        this.conferenceCardsFlushMapper = conferenceCardsFlushMapper;
        this.conferenceRoomCardsFlushMapper = conferenceRoomCardsFlushMapper;
        this.templateTypeMapper = templateTypeMapper;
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
        String serId = apUplinkMessageObject.getMessageId();
        if (MessageUtils.isValidRefreshCardMessageSerId(serId, false)) {
            log.warn("Not refresh cards event : " + StringUtils.trimToEmpty(serId) + ", event canceled");
            return;
        }
        String cardMac = MacUtils.format(extend.getCardMac(), false, " ");
        if (serId.startsWith(Constants.R_SER_ID_PREFIX)) {
            //update meeting_cards
            rSerRetry(serId, cardMac);
        } else if (serId.startsWith(Constants.SC_SER_ID_PREFIX)) {
            //update conference_cards_flush
            scSerRetry(serId, cardMac);
        } else if (serId.startsWith(Constants.SD_SER_ID_PREFIX)) {
            //update conferenceroom_cards_flush
            sdSerRetry(serId, cardMac);
        } else {
            log.warn("Cannot retry, serId : " + serId);
        }
    }

    private void scSerRetry(String serId, String cardMac) {
        ConferenceCardsFlushEntity entity = conferenceCardsFlushMapper.selectByCardMacSerId(cardMac, serId);
        if (entity == null) {
            log.warn("Not found conference cards, ser id : " + serId + ", card mac : " + cardMac);
            return;
        }
        entity.setUpdateTime(LocalDateTime.now());
        String[] infos = serId.split("-");
        if (StringUtils.isEmpty(entity.getStatus())) {
            //retry
            entity.setStatus(CardRefreshStatusEnum.RETRY.getStatus());
            conferenceCardsFlushMapper.updateStatusByCardMacSerId(entity);
            Map<String, List<LabelEntity>> apCardAllocation = apBroker.getApAllocation(new ArrayList<>(Collections.singleton(cardMac)));
            if (MapUtils.isEmpty(apCardAllocation)) {
                //no avaliable ap, update status - > ng
                entity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                conferenceCardsFlushMapper.updateStatusByCardMacSerId(entity);
                log.info("No avaliable ap, retry refresh card picture failed : " + cardMac + ", ser id : " + serId);
                return;
            }
            LabelEntity labelEntity = apCardAllocation.values().iterator().next().get(0);
            String cardType = labelEntity.getScreenType();
            String apMac = apCardAllocation.keySet().iterator().next();
            TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(cardType);
            int packLen = templateTypeBo == null ? 0 : templateTypeBo.getPackLen();
            RefreshCardBo cardBo = RefreshCardBo.builder().mac(cardMac).cardType(cardType).packLen(packLen).build();
            apBroker.refreshCardPicture(MacUtils.format(apMac, true, " "), Collections.singletonList(cardBo),
                    infos[1].toLowerCase(), serId);
            log.info("Retry to refresh card picture : " + cardMac + ", ser id : " + serId);
        } else if (CardRefreshStatusEnum.RETRY.getStatus().equalsIgnoreCase(entity.getStatus())) {
            //already retry, update status - > ng
            entity.setStatus(CardRefreshStatusEnum.NG.getStatus());
            conferenceCardsFlushMapper.updateStatusByCardMacSerId(entity);
            log.info("Already retry to refresh card picture : " + cardMac + ", ser id : " + serId);
        } else {
            log.warn("Cannot retry, status : " + entity.getStatus());
        }
    }

    private void sdSerRetry(String serId, String cardMac) {
        ConferenceRoomCardsFlushEntity entity = conferenceRoomCardsFlushMapper.selectByCardMacSerId(cardMac, serId);
        if (entity == null) {
            log.warn("Not found conference card doorplates, ser id : " + serId + ", card mac : " + cardMac);
            return;
        }
        entity.setUpdateTime(LocalDateTime.now());
        String[] infos = serId.split("-");
        if (StringUtils.isEmpty(entity.getStatus())) {
            //retry
            entity.setStatus(CardRefreshStatusEnum.RETRY.getStatus());
            conferenceRoomCardsFlushMapper.updateStatusByCardMacSerId(entity);
            List<String> cardMacList = new ArrayList<>();
            cardMacList.add(cardMac);
            Map<String, List<LabelEntity>> apCardAllocation = apBroker.getApAllocation(cardMacList);
            if (MapUtils.isEmpty(apCardAllocation)) {
                //no avaliable ap, update status - > ng
                entity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                conferenceRoomCardsFlushMapper.updateStatusByCardMacSerId(entity);
                log.info("No avaliable ap, retry to refresh card doorplate picture failed : " + cardMac + ", ser id : " + serId);
                return;
            }
            LabelEntity labelEntity = apCardAllocation.values().iterator().next().get(0);
            String cardType = labelEntity.getScreenType();
            String apMac = apCardAllocation.keySet().iterator().next();
            TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(cardType);
            int packLen = templateTypeBo == null ? 0 : templateTypeBo.getPackLen();
            RefreshCardBo cardBo = RefreshCardBo.builder().mac(cardMac).cardType(cardType).packLen(packLen).build();
            apBroker.refreshCardPicture(MacUtils.format(apMac, true, " "), Collections.singletonList(cardBo),
                    infos[1].toLowerCase(), serId);
            log.info("Retry to refresh card doorplate picture : " + cardMac + ", ser id : " + serId);
        } else if (CardRefreshStatusEnum.RETRY.getStatus().equalsIgnoreCase(entity.getStatus())) {
            //already retry, update status - > ng
            entity.setStatus(CardRefreshStatusEnum.NG.getStatus());
            conferenceRoomCardsFlushMapper.updateStatusByCardMacSerId(entity);
            log.info("Already retry to refresh card doorplate picture : " + cardMac + ", ser id : " + serId);
        } else {
            log.warn("Cannot retry, status : " + entity.getStatus());
        }
    }

    private void rSerRetry(String serId, String cardMac) {
        MeetingCardsQo qo = MeetingCardsQo.builder()
                .serId(serId)
                .cardMac(cardMac)
                .build();
        MeetingCardsEntity entity = meetingMapper.selectByCardMacSerId(qo);
        if (entity == null) {
            log.warn("Not found meeting cards, ser id : " + serId + ", card mac : " + cardMac);
            return;
        }
        entity.setUpdateTime(LocalDateTime.now());
        String[] infos = serId.split("-");
        if (StringUtils.isEmpty(entity.getStatus())
                || CardRefreshStatusEnum.START.getStatus().equalsIgnoreCase(entity.getStatus())
                || CardRefreshStatusEnum.REFRESHING.getStatus().equalsIgnoreCase(entity.getStatus())) {
            //retry
            entity.setStatus(CardRefreshStatusEnum.RETRY.getStatus());
            meetingMapper.updateMeetingCardsStatusByCardMacSerId(entity);
            List<String> cardMacList = new ArrayList<>();
            cardMacList.add(cardMac);
            Map<String, List<LabelEntity>> apCardAllocation = apBroker.getApAllocation(cardMacList);
            if (MapUtils.isEmpty(apCardAllocation)) {
                //no avaliable ap, update status - > ng
                entity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                meetingMapper.updateMeetingCardsStatusByCardMacSerId(entity);
                log.info("No avaliable ap, retry to refresh card picture failed : " + entity.getCardMac() + ", ser id : " + serId);
                return;
            }
            LabelEntity labelEntity = apCardAllocation.values().iterator().next().get(0);
            String cardType = labelEntity.getScreenType();
            String apMac = apCardAllocation.keySet().iterator().next();
            TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(cardType);
            int packLen = templateTypeBo == null ? 0 : templateTypeBo.getPackLen();
            RefreshCardBo cardBo = RefreshCardBo.builder().mac(cardMac).cardType(cardType).packLen(packLen).build();
            apBroker.refreshCardPicture(MacUtils.format(apMac, true, " "), Collections.singletonList(cardBo),
                    infos[1].toLowerCase(), serId);
            log.info("Retry to refresh card picture : " + cardMac + ", ser id : " + serId);
        } else if (CardRefreshStatusEnum.RETRY.getStatus().equalsIgnoreCase(entity.getStatus())) {
            //already retry, update status - > ng
            entity.setStatus(CardRefreshStatusEnum.NG.getStatus());
            meetingMapper.updateMeetingCardsStatusByCardMacSerId(entity);
            meetingMapper.updateMeetingCardsCountByMeetingId(entity.getMeetingId());
            log.info("Already retry to refresh card picture : " + entity.getCardMac() + ", ser id : " + serId);
        } else {
            log.warn("Cannot retry, status : " + entity.getStatus());
        }
    }
}
