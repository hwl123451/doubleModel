package com.boe.epd.scp.device.broker.ap;

import com.boe.epd.scp.device.broker.AbstractBroker;
import com.boe.epd.scp.device.broker.Constants;
import com.boe.epd.scp.device.broker.Device;
import com.boe.epd.scp.device.broker.ap.event.*;
import com.boe.epd.scp.device.broker.message.DefaultDownlinkMessage;
import com.boe.epd.scp.device.broker.message.DefaultUplinkMessage;
import com.boe.epd.scp.device.broker.message.DownlinkMessage;
import com.boe.epd.scp.device.broker.message.UplinkMessage;
import com.boe.epd.scp.device.broker.mqtt.MqttConfig;
import com.boe.epd.scp.device.broker.mqtt.MqttGateway;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.event.DefaultEventListenersRegistry;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.boe.epd.scp.device.broker.util.MessageUtils.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
@SuppressWarnings("rawtypes")
public class ApBroker extends AbstractBroker {
    private static final Integer MAX_REFRESH_CARDS_PER_GROUP = 6;
    private static final Integer REFRESH_GROUP_INTERVAL = 100;
    @Value("${application.image-bin-url}")
    public String imageBinUrl;
    @Resource
    private MqttGateway mqttGateway;
    @Resource(name = MqttConfig.UPLINK)
    private MessageProducer messageProducer;
    @Resource
    private ApAllocator apAllocator;
    @Resource
    private MeetingMapper meetingMapper;
    @Resource
    private ConferenceCardsFlushMapper conferenceCardsFlushMapper;
    @Resource
    private ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper;
    @Resource
    private ApMapper apMapper;
    @Resource
    private LabelMapper labelMapper;
    @Resource
    private CardMapper cardMapper;
    private DefaultEventListenersRegistry eventListenersRegistry;

    /**
     * initialize ap report event listener
     */
    @PostConstruct
    private void initEventListenerRegistry() {
        eventListenersRegistry = new DefaultEventListenersRegistry();
        eventListenersRegistry.register(RefreshCardResultType.OK, "RefreshCardResultUpdate", new RefreshCardResultUpdateListener(meetingMapper, conferenceCardsFlushMapper, conferenceRoomCardsFlushMapper));
        eventListenersRegistry.register(RefreshCardResultType.TIME_OUT, "RefreshCardResultUpdate", new RefreshCardResultUpdateListener(meetingMapper, conferenceCardsFlushMapper, conferenceRoomCardsFlushMapper));
        eventListenersRegistry.register(RefreshCardResultType.DOWNLOAD_ERROR, "RefreshCardResultUpdate", new RefreshCardResultUpdateListener(meetingMapper, conferenceCardsFlushMapper, conferenceRoomCardsFlushMapper));
        eventListenersRegistry.register(RefreshCardResultType.NG, "RefreshCardRetry", new RefreshCardRetryListener(this, meetingMapper, conferenceCardsFlushMapper, conferenceRoomCardsFlushMapper));
        eventListenersRegistry.register(RefreshCardResultType.RESPONSE, "RefreshCardResponse", new RefreshCardResponseListener(meetingMapper, conferenceCardsFlushMapper, conferenceRoomCardsFlushMapper));
        eventListenersRegistry.register(ReportType.AP, "ApReport", new ApReportEventListener(apMapper));
        eventListenersRegistry.register(ReportType.CARD, "CardReport", new CardReportEventListener(labelMapper, cardMapper));
    }

    /**
     * add mqtt shared subscriptions for all ap
     */
    @PostConstruct
    private void loadReportListener() {
        List<String> apMacList = apMapper.selectAllImeis();
        if (CollectionUtils.isNotEmpty(apMacList)) {
            apMacList.forEach(apMac -> {
                try {
                    addSharedReportListener(apMac, false);
                } catch (Exception ex) {
                    log.error("Load report listener error : " + StringUtils.trimToEmpty(apMac), ex);
                }
            });
        }
    }

    /**
     * refresh card picture
     *
     * @param cardMac specified mac of refreshing card
     * @param side    side of card for refreshing
     */
    public void refreshCardPicture(String cardMac, String side) {
        List<String> cardMacList = new ArrayList<>();
        cardMacList.add(cardMac);
        refreshCardPicture(cardMacList, side, () -> "r-" + side.toLowerCase() + "-" + System.currentTimeMillis());
    }

    /**
     * refresh card picture
     *
     * @param cardMac            specified mac of refreshing card
     * @param side               side of card for refreshing
     * @param messageIdGenerator message id generator function
     */
    public void refreshCardPicture(String cardMac, String side, Supplier<String> messageIdGenerator) {
        List<String> cardMacList = new ArrayList<>();
        cardMacList.add(cardMac);
        refreshCardPicture(cardMacList, side, messageIdGenerator);
    }

    /**
     * refresh card picture
     *
     * @param apMac              specified mac of ap for refreshing cards
     * @param cardMac            specified mac of refreshing card
     * @param side               side of card for refreshing
     * @param messageIdGenerator message id generator function
     */
    public void refreshCardPicture(String apMac, String cardMac, String side, Supplier<String> messageIdGenerator) {
        List<String> cardMacList = new ArrayList<>();
        cardMacList.add(cardMac);
        refreshCardPicture(apMac, cardMacList, side, messageIdGenerator.get());
    }

    /**
     * refresh card picture
     *
     * @param cardMacList specified mac of refreshing card list
     * @param side        side of card for refreshing
     */
    public void refreshCardPicture(List<String> cardMacList, String side) {
        refreshCardPicture(cardMacList, side, () -> "r-" + side + "-" + System.currentTimeMillis());
    }

    /**
     * refresh card picture
     *
     * @param cardMacList        specified mac of refreshing card list
     * @param side               side of card for refreshing
     * @param messageIdGenerator message id generator function
     */
    public void refreshCardPicture(List<String> cardMacList, String side,
                                   Supplier<String> messageIdGenerator) {
        refreshCardPicture(cardMacList, side, messageIdGenerator.get());
    }

    /**
     * refresh card picture
     *
     * @param cardMacList specified mac of refreshing card list
     * @param side        side of card for refreshing
     * @param messageId   specified message id
     */
    public void refreshCardPicture(List<String> cardMacList, String side, String messageId) {
        //allocate ap for card refreshing
        Map<String, List<LabelEntity>> apCardAllocation = apAllocator.allocate(cardMacList);
        if (MapUtils.isEmpty(apCardAllocation)) {
            log.warn("Cards cannot allocate aps : " + messageId);
            return;
        }
        apCardAllocation.forEach((apMac, labelEntityList) -> {
            List<String> cardMacs = new ArrayList<>();
            for (LabelEntity labelEntity : labelEntityList) {
                cardMacs.add(labelEntity.getImei());
            }
            refreshCardPicture(apMac, cardMacs, side, messageId);
        });
    }

    /**
     * refresh card picture
     *
     * @param apMac       specified mac of ap for refreshing cards
     * @param cardMacList specified mac of refreshing card list
     * @param side        side of card for refreshing
     * @param messageId   specified message id
     */
    public void refreshCardPicture(String apMac, List<String> cardMacList, String side,
                                   String messageId) {
        if (!MacUtils.isMac(apMac)) {
            throw new IllegalArgumentException("Ap mac is illegal : " + StringUtils.trimToEmpty(apMac));
        }
        if (CollectionUtils.isEmpty(cardMacList)) {
            throw new IllegalArgumentException("Card mac list not be null");
        }
        if (!"a,b,ab".contains(side.toLowerCase())) {
            throw new IllegalArgumentException("Side is illegal : " + StringUtils.trimToEmpty(side));
        }
        if (StringUtils.isEmpty(messageId)) {
            throw new IllegalArgumentException("Message id not be null");
        }
        Device device = new Device(MacUtils.format(apMac, true, " "), Device.Category.AP);
        RefreshCardPictureMessageEncoder encoder = new RefreshCardPictureMessageEncoder();
        //group cards, 6 cards per refreshing
        int size = cardMacList.size();
        int group = (size - 1) / MAX_REFRESH_CARDS_PER_GROUP + 1;
        for (int i = 0; i < group; i++) {
            if (i > 0) {
                try {
                    Thread.sleep(REFRESH_GROUP_INTERVAL);
                } catch (InterruptedException ignored) {
                }
            }
            List<String> groupCardMacList = cardMacList.subList(i * MAX_REFRESH_CARDS_PER_GROUP,
                    Math.min((i + 1) * MAX_REFRESH_CARDS_PER_GROUP, size));
            RefreshCardPicturePayload update = RefreshCardPicturePayload.builder()
                    .targetMacList(groupCardMacList)
                    .side(side.toLowerCase())
                    .pictureUrl(imageBinUrl)
                    .build();
            DefaultDownlinkMessage<RefreshCardPicturePayload, String> message = new DefaultDownlinkMessage<>(messageId, device, update);
            this.send(message, encoder);
        }
    }

    /**
     * add mqtt shared subscriptions for ap
     *
     * @param apMac             specified mac of ap for subscription
     * @param broadcastForShare whether to notify other service to subscribe shared topic
     */
    public void addSharedReportListener(String apMac, boolean broadcastForShare) {
        if (!MacUtils.isMac(apMac)) {
            throw new IllegalArgumentException("Ap mac is illegal : " + StringUtils.trimToEmpty(apMac));
        }
        MqttPahoMessageDrivenChannelAdapter adapter = (MqttPahoMessageDrivenChannelAdapter) messageProducer;
//        String topic = getSharedApReportTopic(apMac);
        String topic = getApReportTopic(apMac);
        if (!Arrays.asList(adapter.getTopic()).contains(topic)) {
            adapter.addTopic(topic);
        }
        if (broadcastForShare) {
            mqttGateway.send(getShareApReportListenerTopic(), getShareApReportListenerPayload(apMac));
        }
    }

    /**
     * unsubscribe mqtt shared subscriptions for ap
     *
     * @param apMac specified mac of ap for unsubscribing
     */
    public void removeSharedReportListener(String apMac) {
        if (!MacUtils.isMac(apMac)) {
            throw new IllegalArgumentException("Ap mac is illegal : " + StringUtils.trimToEmpty(apMac));
        }
//        ((MqttPahoMessageDrivenChannelAdapter) messageProducer).removeTopic(getSharedApReportTopic(apMac));
        ((MqttPahoMessageDrivenChannelAdapter) messageProducer).removeTopic(getApReportTopic(apMac));
    }

    /**
     * process uplink message of ap
     *
     * @param apMac  specified mac of ap for processing
     * @param report uplink message
     */
    public void receiveReport(String apMac, String report) {
        apMac = StringUtils.isEmpty(apMac) ? Constants.EMPTY_MAC : MacUtils.format(apMac, true, " ");
        Device device = new Device(apMac, Device.Category.AP);
        String messageId = System.currentTimeMillis() + "";
        DefaultUplinkMessage<String, ApUplinkMessageObject> message = new DefaultUplinkMessage<>(messageId, device, report);
        this.receive(message, new ApUplinkMessageDecoder());
    }

    /**
     * get ap allocation for card refreshing
     *
     * @param cardMacList specified mac of refreshing card list
     * @return allocation map, key:ap mac, value: list of cards
     */
    public Map<String, List<LabelEntity>> getApAllocation(List<String> cardMacList) {
        return apAllocator.allocate(cardMacList);
    }

    @Override
    protected void doSend(DownlinkMessage downlinkMessage) {
        mqttGateway.send(getApEmitTopic(downlinkMessage.getDevice().getId()), downlinkMessage.get().toString());
    }

    @Override
    protected void doReceive(UplinkMessage uplinkMessage) {
        Object msgObj = uplinkMessage.get();
        if (msgObj instanceof ApUplinkMessageObject) {
            ApUplinkMessageObject apUplinkMessageObject = (ApUplinkMessageObject) msgObj;
            //fire event based on uplink message type
            switch (apUplinkMessageObject.getType()) {
                case AP_REPORT:
                    //ap report
                    fireApReportEvent(apUplinkMessageObject);
                    break;
                case CARD_REPORT:
                    //card report
                    fireCardReportEvent(apUplinkMessageObject);
                    break;
                case AP_RESPONSE_RESULT:
                    //refreshing result
                    log.info("Recevice ap response result : " + apUplinkMessageObject.getMessageId());
                    fireRefreshCardResultEvent(apUplinkMessageObject);
                    break;
                case AP_RESPONSE:
                    log.info("Recevice ap response : " + apUplinkMessageObject.getMessageId());
                    fireRefreshCardResponseEvent(apUplinkMessageObject);
                    break;
                default:
                    log.warn("Not support ap uplink message object : " + apUplinkMessageObject.getType());
            }
        } else {
            log.warn("Not support message : " + msgObj.getClass().getName());
        }
    }

    private void fireRefreshCardResultEvent(ApUplinkMessageObject apUplinkMessageObject) {
        RefreshCardPictureResultExtend extend = (RefreshCardPictureResultExtend) apUplinkMessageObject.getExtend();
        if (extend == null || extend.getResult() == null) {
            log.warn("Extend result must not be null");
            return;
        }
        switch (extend.getResult()) {
            case OK:
                eventListenersRegistry.asyncFireEvent(RefreshCardResultType.OK,
                        new RefreshCardResultEvent(apUplinkMessageObject, RefreshCardResultType.OK));
                break;
            case NG:
                eventListenersRegistry.asyncFireEvent(RefreshCardResultType.NG,
                        new RefreshCardResultEvent(apUplinkMessageObject, RefreshCardResultType.NG));
                break;
            case TIME_OUT:
                eventListenersRegistry.asyncFireEvent(RefreshCardResultType.TIME_OUT,
                        new RefreshCardResultEvent(apUplinkMessageObject, RefreshCardResultType.TIME_OUT));
                break;
            case DOWNLOAD_ERROR:
                eventListenersRegistry.asyncFireEvent(RefreshCardResultType.DOWNLOAD_ERROR,
                        new RefreshCardResultEvent(apUplinkMessageObject, RefreshCardResultType.DOWNLOAD_ERROR));
                break;
            default:
                log.warn("Cannot fire refresh card result event : " + extend.getResult());
        }
    }

    private void fireApReportEvent(ApUplinkMessageObject apUplinkMessageObject) {
        eventListenersRegistry.asyncFireEvent(ReportType.AP, new ReportEvent(apUplinkMessageObject, ReportType.AP));
    }

    private void fireCardReportEvent(ApUplinkMessageObject apUplinkMessageObject) {
        eventListenersRegistry.asyncFireEvent(ReportType.CARD, new ReportEvent(apUplinkMessageObject, ReportType.CARD));
    }

    private void fireRefreshCardResponseEvent(ApUplinkMessageObject apUplinkMessageObject) {
        eventListenersRegistry.asyncFireEvent(RefreshCardResultType.RESPONSE,
                new RefreshCardResultEvent(apUplinkMessageObject, RefreshCardResultType.RESPONSE));
    }

}
