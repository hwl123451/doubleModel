package com.boe.epd.scp.domain.meeting.service;

import com.boe.epd.scp.application.criteria.MeetingCriteria;
import com.boe.epd.scp.application.criteria.MeetingTemplateCriteria;
import com.boe.epd.scp.application.service.DistributionTask;
import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.meeting.beans.Meeting;
import com.boe.epd.scp.domain.meeting.beans.MeetingCardSync;
import com.boe.epd.scp.domain.meeting.beans.MeetingCards;
import com.boe.epd.scp.domain.meeting.beans.MeetingTemplate;
import com.boe.epd.scp.domain.meeting.converter.MeetingCardsConverter;
import com.boe.epd.scp.domain.meeting.converter.MeetingConverter;
import com.boe.epd.scp.image.engine.EpdCategory;
import com.boe.epd.scp.image.engine.StandardImageGenerator;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.infrastructure.util.TemplateUtils;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
import com.boe.epd.scp.repository.bo.meeting.MeetingTemplateBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.*;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.LabelMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import com.boe.epd.scp.repository.mapper.TemplateTypeMapper;
import com.boe.epd.scp.repository.mapper.WifiAndBluetoothDeviceMapper;
import com.boe.epd.scp.repository.qo.MeetingCardsQo;
import com.boe.epd.scp.repository.qo.MeetingQo;
import com.boe.epd.scp.repository.qo.MeetingTemplateQo;
import com.boe.epd.scp.scheduler.Constants;
import com.boe.epd.scp.scheduler.QuartzSchedulerAdapter;
import com.boe.epd.scp.scheduler.job.CardsRefreshTimeoutCheckJob;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/21 16:34
 */
@Service
@Slf4j
public class MeetingService {

    @Resource
    private MeetingMapper meetingMapper;
    @Resource
    private TemplateTypeMapper templateTypeMapper;
    @Resource
    private ApBroker apBroker;
    @Resource
    private StandardImageGenerator standardImageGenerator;
    @Value("${application.bin-path}")
    private String binPath;

    @Resource
    DistributionTask distributionTask;

    @Autowired
    private Sequence sequence;
    @Autowired
    private QuartzSchedulerAdapter quartzSchedulerAdapter;
    @Value("${application.job.cards-refresh-timeout-check-cron}")
    private String cardsRefreshTimeoutCheckCron;

    @Autowired
    private WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;

    @PostConstruct
    public void cardsStatusCheck() {
        try {
            quartzSchedulerAdapter.scheduleCronJob(Constants.CARDS_RFRESH_TIMEOUT_CHECK_JOB,
                    Constants.REFRESH_JOB_GROUP, CardsRefreshTimeoutCheckJob.class,
                    Collections.emptyMap(), cardsRefreshTimeoutCheckCron, true);
        } catch (Exception ex) {
            log.error("Schedule cards refresh timeout check job error", ex);
        }
    }

    public String addMeeting(MeetingCriteria criteria) {
        MeetingEntity entity = MeetingConverter.INSTANCE.convert2Entity(criteria);
        entity.setId("h" + sequence.nextId());
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        entity.setCreateTime(LocalDateTime.now());
        meetingMapper.insertMeeting(entity);
        return entity.getId();
    }

    public int addMeetingCards(String meetingId, List<MeetingTemplateCriteria.CardTemplateCriteria> cards) {
        List<MeetingCardsEntity> list = new ArrayList<>();
        var userId = RequestHeaderContextHolder.getUserId();
        var now = LocalDateTime.now();
        int index = 0;
        for (MeetingTemplateCriteria.CardTemplateCriteria c : cards) {
            // 转换模板参数
            var stringBlocks = TemplateUtils.convertParams2StringBlocks(c.getParams());
            MeetingCardsEntity entity = MeetingCardsEntity.builder()
                    .id("h" + sequence.nextId())
                    .meetingId(meetingId)
                    .cardId(c.getId())
                    .cardMac(c.getMac())
                    .cardName(c.getName())
                    .stringBlocks(stringBlocks)
                    .userId(userId)
                    .createTime(now.plus(index++, ChronoUnit.MILLIS))
                    .build();
            list.add(entity);
        }
        return meetingMapper.insertMeetingCards(list);
    }

    public int addMeetingCards(String meetingId, List<MeetingTemplateCriteria.CardTemplateCriteria> cards, List<MeetingCardsEntity> entities) {
        List<MeetingCardsEntity> list = new ArrayList<>();
        Map<String, MeetingCardsEntity> entityMap = new HashMap<>();
        for (MeetingCardsEntity entity : entities) {
            entityMap.put(entity.getCardId(), entity);
        }
        var userId = RequestHeaderContextHolder.getUserId();
        var now = LocalDateTime.now();
        int index = 0;
        for (MeetingTemplateCriteria.CardTemplateCriteria c : cards) {
            // 转换模板参数
            var stringBlocks = TemplateUtils.convertParams2StringBlocks(c.getParams());
            MeetingCardsEntity entity = MeetingCardsEntity.builder()
                    .id("h" + sequence.nextId())
                    .meetingId(meetingId)
                    .cardId(c.getId())
                    .cardMac(c.getMac())
                    .cardName(c.getName())
                    .stringBlocks(stringBlocks)
                    .userId(userId)
                    .createTime(now.plus(index++, ChronoUnit.MILLIS))
                    .build();
            MeetingCardsEntity originEntity = entityMap.get(c.getId());
            if (originEntity != null) {
                entity.setStatus(originEntity.getStatus());
                entity.setSerId(originEntity.getSerId());
                entity.setUpdateTime(originEntity.getUpdateTime());
                entity.setCreateTime(originEntity.getCreateTime());
            }
            list.add(entity);
        }
        return meetingMapper.insertMeetingCards(list);
    }

    public int removeMeeting(String meetingId) {
        return meetingMapper.deleteMeeting(meetingId);
    }

    public int removeMeetingCards(String meetingId) {
        return meetingMapper.deleteMeetingCards(meetingId);
    }

    public int editMeeting(MeetingCriteria criteria) {
        MeetingEntity entity = MeetingConverter.INSTANCE.convert2Entity(criteria);
        return meetingMapper.updateMeeting(entity);
    }

    /**
     * 分页查询
     *
     * @param qo
     * @return
     */
    public PageInfo<Meeting> page(MeetingQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<MeetingEntity> pageInfo = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> meetingMapper.list(qo));
        return MeetingConverter.INSTANCE.convert2Domains(pageInfo);
    }

    public PageInfo<MeetingCards> pageCards(MeetingCardsQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<MeetingCardsEntity> pageInfo = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> meetingMapper.listCards(qo));
        return MeetingCardsConverter.INSTANCE.convert2Domains(pageInfo);
    }

    public List<MeetingTemplate> listMeetingTemplate(MeetingTemplateQo qo) {
        List<MeetingTemplateBo> bos = meetingMapper.listMeetingTemplate(qo);
        return MeetingCardsConverter.INSTANCE.convert2Domains(bos);
    }

    public int editMeetingCardsByMeetingId(MeetingCardsEntity entity) {
        entity.setUpdateTime(LocalDateTime.now());
        return meetingMapper.updateMeetingCardsByCondition(entity);
    }

    public Meeting detailMeetingTemplate(String meetingId) {
        MeetingEntity entity = meetingMapper.selectMeetingByPrimaryKey(meetingId);
        return MeetingConverter.INSTANCE.convert2Domain(entity);
    }

    @Async
    public void cardsAsyncByAp(List<MeetingCardSync> syncList,String type) {
        if (CollectionUtils.isEmpty(syncList)) {
            throw new BusinessException("Sync cards must not be null");
        }
        if(type.equals("WIFI"))
            cardsSyncByWifi(syncList);
        else
            cardsSyncByAp(syncList);
    }

    @Resource
    private LabelMapper labelMapper;


    public void cardsSyncByAp(List<MeetingCardSync> syncList) {
        if (CollectionUtils.isEmpty(syncList)) {
            throw new BusinessException("Sync cards must not be null");
        }
        List<String> meetingCardIdList = new ArrayList<>(syncList.size());
        Map<String, MeetingCardSync> cardMacSyncMap = new HashMap<>(syncList.size());
        syncList.forEach(cardSync -> {
            meetingCardIdList.add(cardSync.getMeetingCardId());
            cardMacSyncMap.put(cardSync.getCardMac(), cardSync);
        });
        List<MeetingCardsEntity> meetingCardsEntities = meetingMapper.selectMeetingCardsByIds(meetingCardIdList);
        if (CollectionUtils.isEmpty(meetingCardsEntities)) {
            log.warn("Sync cards not found");
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        //把所有待更新的状态重置到失败状态
        meetingMapper.updateMeetingCardsStatusByIds(meetingCardIdList, CardRefreshStatusEnum.NG.getStatus(), now);
        Map<String, List<MeetingCardsEntity>> meetingIdCardsMap = new HashMap<>();

        for (MeetingCardsEntity entity : meetingCardsEntities) {
            if (!meetingIdCardsMap.containsKey(entity.getMeetingId())) {
                meetingIdCardsMap.put(entity.getMeetingId(), new ArrayList<>());
                meetingMapper.updateMeetingCardsCountTimeByMeetingId(entity.getMeetingId(), now);
            }
            meetingIdCardsMap.get(entity.getMeetingId()).add(entity);
        }
        meetingIdCardsMap.forEach((meetingId, meetingCardEntities) -> {
            List<String> cardMacList = meetingCardEntities.stream().map(MeetingCardsEntity::getCardMac).collect(Collectors.toCollection(() -> new ArrayList<>(meetingCardEntities.size())));
            Map<String, List<LabelEntity>> apCardAllocation = apBroker.getApAllocation(cardMacList);
            String side = cardMacSyncMap.get(meetingCardEntities.get(0).getCardMac()).getSide().toLowerCase();
            String messageId = side + "-" + System.currentTimeMillis() / 1000;
            String userId = meetingCardEntities.get(0).getUserId();
            final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                    .meetingId(meetingId)
                    .updateTime(LocalDateTime.now())
                    .build();
            if (MapUtils.isEmpty(apCardAllocation)) {
                log.warn("Cards cannot allocate ap");
                cardEntity.setSerId("r-" + messageId);
                cardEntity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                cardMacList.forEach(cardMac -> {
                    cardEntity.setCardMac(cardMac);
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                });
                return;
            }
            List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();
            AtomicInteger index = new AtomicInteger();
            apCardAllocation.forEach((apMac, labelEntities) -> {
                List<RefreshCardBo> cardBos = new ArrayList<>(labelEntities.size());
                Map<String, LabelEntity> labelEntityMap = new HashMap<>(labelEntities.size());
                for (LabelEntity labelEntity : labelEntities) {
                    cardBos.add(RefreshCardBo.builder().mac(labelEntity.getImei()).cardType(labelEntity.getScreenType()).build());
                    labelEntityMap.put(labelEntity.getImei(), labelEntity);
                }
                try {
                    String serId = apCardAllocation.size() == 1 ?
                            "r-" + messageId : "r" + MessageUtils.getMsgPrefix(index.getAndIncrement()) + "-" + messageId;
                    cardEntity.setSerId(serId);
                    List<RefreshCardBo> finalCardBoList = new ArrayList<>(cardBos);
                    cardBos.forEach(cardBo -> {
                        String cardMac = cardBo.getMac();
                        MeetingCardSync cardSync = cardMacSyncMap.get(cardMac);
                        if (cardSync == null) {
                            return;
                        }
                        LabelEntity labelEntity = labelEntityMap.get(cardMac);
                        String cardType = labelEntity.getScreenType();
                        TemplateTypeBo templateTypeBo = templateTypeBoList.stream().filter(o -> o.getCardType().equals(cardType)).findFirst().orElse(null);
                        cardBo.setPackLen(templateTypeBo == null ? 0 : templateTypeBo.getPackLen());
                        String screenType = cardSync.getScreenType();
                        Integer templateSize = screenType.contains("_") ?
                                Integer.parseInt(screenType.split("_")[1]) : Integer.parseInt(screenType);
                        if (!standardImageGenerator.generateFromTemplate(templateSize, cardSync.getBlocks(),
                                userId, cardSync.getStringBlocks(),
                                cardSync.getBackgroundPath(),
                                binPath + File.separator + MacUtils.format(cardSync.getCardMac(), true, "") + ".bin",
                                EpdCategory.BLUETOOTH, templateTypeBo)) {
                            cardEntity.setCardMac(cardMac);
                            cardEntity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                            meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                            finalCardBoList.remove(cardBo);
                            log.warn("Failed to generate card image file : " + cardBo);
                        } else {
                            cardEntity.setStatus(CardRefreshStatusEnum.START.getStatus());
                            cardEntity.setCardMac(cardMac);
                            meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                        }
                    });
                    if (CollectionUtils.isEmpty(finalCardBoList)) {
                        StringBuilder builder = new StringBuilder();
                        cardBos.forEach(cardBo -> builder.append(cardBo.getMac()).append(" "));
                        log.warn("Failed to generate card image files : " + builder);
                    } else {
                        apBroker.refreshCardPicture(apMac, finalCardBoList, side, serId);

                    }
                } catch (Exception ex) {
                    StringBuilder builder = new StringBuilder();
                    builder.append("[");
                    cardBos.forEach(cardBo -> builder.append(cardBo.getMac()).append(" "));
                    builder.append("]");
                    log.error("Ap[" + apMac + "] sync cards" + builder + " error", ex);
                }
            });
        });
    }


    public void cardsSyncByWifi(List<MeetingCardSync> syncList) {
        log.error("进入wifi刷图");
        if (CollectionUtils.isEmpty(syncList)) {
            throw new BusinessException("Sync cards must not be null");
        }
        List<String> meetingCardIdList = new ArrayList<>(syncList.size());
        Map<String, MeetingCardSync> cardMacSyncMap = new HashMap<>(syncList.size());
        syncList.forEach(cardSync -> {
            meetingCardIdList.add(cardSync.getMeetingCardId());
            cardMacSyncMap.put(cardSync.getCardMac(), cardSync);
        });
        List<MeetingCardsEntity> meetingCardsEntities = meetingMapper.selectMeetingCardsByIds(meetingCardIdList);
        if (CollectionUtils.isEmpty(meetingCardsEntities)) {
            log.warn("Sync cards not found");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        //把所有待更新的状态重置到失败状态
        meetingMapper.updateMeetingCardsStatusByIds(meetingCardIdList, CardRefreshStatusEnum.NG.getStatus(), now);
        Map<String, List<MeetingCardsEntity>> meetingIdCardsMap = new HashMap<>();

        for (MeetingCardsEntity entity : meetingCardsEntities) {
            if (!meetingIdCardsMap.containsKey(entity.getMeetingId())) {
                meetingIdCardsMap.put(entity.getMeetingId(), new ArrayList<>());
                meetingMapper.updateMeetingCardsCountTimeByMeetingId(entity.getMeetingId(), now);
            }
            meetingIdCardsMap.get(entity.getMeetingId()).add(entity);
        }
        meetingIdCardsMap.forEach((meetingId, meetingCardEntities) -> {
            List<String> cardMacList = meetingCardEntities.stream().map(MeetingCardsEntity::getCardMac).collect(Collectors.toCollection(() -> new ArrayList<>(meetingCardEntities.size())));

            List<String> finalCardMacList = cardMacList.stream().map(cardMac -> MacUtils.format(cardMac, false, " ")).collect(Collectors.toList());
            List<WifiAndBluetoothDeviceEntity> labels = wifiAndBluetoothDeviceMapper.selectByImeiList(finalCardMacList);
           // List<LabelEntity> labels = labelMapper.selectByImeiList(finalCardMacList);

            String side = cardMacSyncMap.get(meetingCardEntities.get(0).getCardMac()).getSide().toLowerCase();
            String messageId = side + "-" + System.currentTimeMillis() / 1000;
            String userId = meetingCardEntities.get(0).getUserId();
            final MeetingCardsEntity cardEntity = MeetingCardsEntity.builder()
                    .meetingId(meetingId)
                    .build();

            List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();
            AtomicInteger index = new AtomicInteger();
            List<RefreshCardBo> cardBos = new ArrayList<>(labels.size());
            Map<String, WifiAndBluetoothDeviceEntity> labelEntityMap = new HashMap<>(labels.size());
            // 构建设备列表和映射
            for (WifiAndBluetoothDeviceEntity labelEntity : labels) {
                cardBos.add(RefreshCardBo.builder()
                        .mac(labelEntity.getMac())
                        .cardType(labelEntity.getEpdSize())
                        .build());
                labelEntityMap.put(labelEntity.getMac(), labelEntity);
            }

            String serId = "r-" + messageId; // 简化serId，不再需要AP前缀
            List<RefreshCardBo> finalCardBoList = new ArrayList<>(cardBos);
            String uuid = String.valueOf(UUID.randomUUID());
            cardBos.forEach(cardBo -> {
                String cardMac = cardBo.getMac();
                MeetingCardSync cardSync = cardMacSyncMap.get(cardMac);
                if (cardSync == null) {
                    log.error("设备[{}]同步数据不存在，跳过", cardMac);
                    return;
                }


                WifiAndBluetoothDeviceEntity labelEntity = labelEntityMap.get(cardMac);
                String cardType = labelEntity.getEpdSize();

                TemplateTypeBo templateTypeBo = templateTypeBoList.stream()
                        .filter(o -> o.getCardType().equals(cardType))
                        .findFirst()
                        .orElse(null);

                cardBo.setPackLen(templateTypeBo == null ? 0 : templateTypeBo.getPackLen());
                templateTypeBo.setCompressVer(0);

                String screenType = cardSync.getScreenType();
                Integer templateSize = screenType.contains("_") ?
                        Integer.parseInt(screenType.split("_")[1]) : Integer.parseInt(screenType);
                String binName =MacUtils.format(cardSync.getCardMac(), true, "") + ".bin";
                OrderEntity orderEntity = new OrderEntity(meetingId,side,serId,binName);
                // 生成图片文件
                if (!standardImageGenerator.generateFromTemplate(templateSize, cardSync.getBlocks(),
                        userId, cardSync.getStringBlocks(),
                        cardSync.getBackgroundPath(),
                        binPath + File.separator + MacUtils.format(cardSync.getCardMac(), true, "") + ".bin",
                        EpdCategory.BLUETOOTH, templateTypeBo)) {

                    // 生成失败，更新状态并移除
                    cardEntity.setCardMac(cardMac);
                    cardEntity.setStatus(CardRefreshStatusEnum.NG.getStatus());
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                    finalCardBoList.remove(cardBo);
                    log.warn("生成图片失败，设备MAC: {}", cardBo);

                } else {
                    // 生成成功，更新状态
                    cardEntity.setStatus(CardRefreshStatusEnum.START.getStatus());
                    cardEntity.setCardMac(cardMac);
                    meetingMapper.updateMeetingCardsByMeetingIdCardMac(cardEntity);
                    //发送
                    distributionTask.sendMessage2Device(orderEntity,cardBo,uuid);
                }
            });

//            // TCP批量下发（不再按AP分组）
//            if (CollectionUtils.isEmpty(finalCardBoList)) {
//                StringBuilder builder = new StringBuilder();
//                cardBos.forEach(cardBo -> builder.append(cardBo.getMac()).append(" "));
//                log.warn("所有设备图片生成失败: {}", builder);
//            } else {
//                // TODO: TCP下发逻辑
//                // 假设你有类似这样的TCP发送器
//                // tcpNettyHandler.sendBatchRefresh(finalCardBoList, serId);
//           //     log.info("TCP批量下发成功，设备数量: {}, serId: {},{}", finalCardBoList.size(), serId,finalCardBoList.get(0));
//
//                // 或者逐个下发
//                finalCardBoList.forEach(cardBo -> {
//
//                });
//            }


        });
    }
}
