package com.boe.epd.scp.scheduler.job;

import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.image.engine.ConferenceRoomDoorplateImageGenerator;
import com.boe.epd.scp.repository.entity.*;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.joda.time.DateTime;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.quartz.QuartzJobBean;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class RefreshDoorplatePictureJob1 extends QuartzJobBean {
    @Resource
    private DoorplateMapper doorplateMapper;
    @Resource
    private CardMapper cardMapper;
    @Resource
    private ConferenceRoomMapper conferenceRoomMapper;
    @Resource
    private ConferenceMapper conferenceMapper;
    @Resource
    private DoorplateTemplateMapper doorplateTemplateMapper;
    @Resource
    private ConferenceRoomDoorplateImageGenerator conferenceRoomDoorplateImageGenerator;
    @Resource
    private ApBroker apBroker;
    @Resource
    private ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper;
    @Value("${application.bin-path}")
    private String binPath;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        JobDataMap jobDataMap = context.getJobDetail().getJobDataMap();
        if (!jobDataMap.containsKey("conferenceId")) {
            log.warn("Refresh doorplates picture job1 stopped : conference id not found");
            return;
        }
        if (!jobDataMap.containsKey("conferenceRoomId")) {
            log.warn("Refresh doorplates picture job1 stopped : conference room id not found");
            return;
        }
        Integer conferenceId = jobDataMap.getInt("conferenceId");
        Integer conferenceRoomId = jobDataMap.getInt("conferenceRoomId");
        log.info("Refresh doorplates picture job1 started , conference room id : " + conferenceRoomId + " , conference id : " + conferenceId);
        //conference room
        ConferenceRoomEntity conferenceRoomEntity = conferenceRoomMapper.selectById(conferenceRoomId);
        if (conferenceRoomEntity == null) {
            log.warn("Refresh doorplates picture job1 stopped : conference room not found, conference room id : " + conferenceRoomId);
            return;
        }
        //doorplates(wifi or bluetooth) of conference room
        List<DoorplateEntity> doorplateEntities =
                doorplateMapper.selectByConferenceRoomId(conferenceRoomId);
        List<CardEntity> cardEntities = cardMapper.selectByConferenceRoomId(conferenceRoomId);
        if (CollectionUtils.isEmpty(doorplateEntities)
                && CollectionUtils.isEmpty(cardEntities)) {
            log.warn("Refresh doorplates picture job1 stopped : conference room not bound doorplates, conference room id : " + conferenceRoomId);
            return;
        }
        //template of doorplate
        List<DoorplateTemplateEntity> doorplateTemplateEntities = doorplateTemplateMapper.listByRoomId(conferenceRoomId);
        if (CollectionUtils.isEmpty(doorplateTemplateEntities)) {
            log.warn("Refresh doorplates picture job1 stopped : template not found, conference room id : " + conferenceRoomId);
            return;
        }
        //conferences : now to 24 o'clock of today
        List<ConferenceEntity> futureConferenceEntities = conferenceMapper.selectFutureByConferenceRoomAndTime(
                conferenceRoomId, DateTime.now().toDate(),
                DateTime.now().withTimeAtStartOfDay().plusHours(24).toDate());
        //specified conference
        ConferenceEntity nextConferenceEntity = conferenceMapper.selectById(conferenceId);
        //remove next conference from future conferences
        if (CollectionUtils.isNotEmpty(futureConferenceEntities) && nextConferenceEntity != null
                && futureConferenceEntities.get(0).getId().equals(nextConferenceEntity.getId())) {
            futureConferenceEntities.remove(0);
        }
        //determine which template to use
        DoorplateTemplateEntity doorplateTemplateEntity = doorplateTemplateEntities.get(0);
        Integer templateSize = Integer.parseInt(doorplateTemplateEntity.getScreenType().replace(".", ""));
        //generate doorplates refreshing pictures
        if (CollectionUtils.isNotEmpty(doorplateEntities)) {
            doorplateEntities.forEach(doorplateEntity -> {
                String imgPath = binPath + File.separator + "doorplate" + File.separator
                        + MacUtils.format(doorplateEntity.getMac(), true, "") + File.separator
                        + "schedule" + File.separator + conferenceRoomId + "_" + conferenceId + ".bin";
                try {
                    if (!conferenceRoomDoorplateImageGenerator.generate(templateSize, doorplateTemplateEntity.getBlocks(),
                            doorplateTemplateEntity.getUserId(), doorplateEntity,
                            conferenceRoomEntity, futureConferenceEntities, nextConferenceEntity,
                            doorplateTemplateEntity.getPath(), imgPath)) {
                        log.warn("Failed to generate doorplate image file : " + doorplateEntity.getMac());
                    }
                } catch (Exception ex) {
                    log.error("Refresh doorplate " + doorplateEntity.getMac() + " picture error", ex);
                }
            });
        }
        //generate cards refreshing pictures
        if (CollectionUtils.isNotEmpty(cardEntities)) {
            List<String> macList = new ArrayList<>(cardEntities.size());
            Map<String, CardEntity> macEntityMap = new HashMap<>(cardEntities.size());
            cardEntities.forEach(entity -> {
                macList.add(entity.getMac());
                macEntityMap.put(entity.getMac(), entity);
            });
            Map<String, List<LabelEntity>> apCardAllcation = apBroker.getApAllocation(macList);
            if (MapUtils.isEmpty(apCardAllcation)) {
                log.warn("Generate card doorplate picture task stopped : conference room not bound ap, conference room id : " + conferenceRoomId);
                return;
            }
            String side = "ab";
            String messageId = side + "-" + System.currentTimeMillis() / 1000;
            AtomicInteger index = new AtomicInteger();
            apCardAllcation.forEach((apMac, labelEntities) -> {
                if (CollectionUtils.isEmpty(labelEntities)) {
                    log.warn("Failed to generate cards image file : ap not found cards");
                    return;
                }
                List<String> cardMacs = new ArrayList<>(labelEntities.size());
                for (LabelEntity labelEntity : labelEntities) {
                    cardMacs.add(labelEntity.getImei());
                }
                try {
                    String serId = apCardAllcation.size() == 1 ?
                            "sd-" + messageId : "sd" + MessageUtils.getMsgPrefix(index.getAndIncrement()) + "-" + messageId;
                    List<String> finalCardMacList = new ArrayList<>(cardMacs);
                    //generate bin files
                    cardMacs.forEach(cardMac -> {
                        if (!conferenceRoomDoorplateImageGenerator.generate(templateSize,
                                doorplateTemplateEntity.getBlocks(), doorplateTemplateEntity.getUserId(),
                                macEntityMap.get(cardMac), conferenceRoomEntity, futureConferenceEntities, nextConferenceEntity,
                                doorplateTemplateEntity.getPath(),
                                binPath + File.separator + MacUtils.format(cardMac, true, "") + ".bin")) {
                            finalCardMacList.remove(cardMac);
                            log.warn("Failed to generate card image file : " + cardMac);
                        }
                    });
                    if (CollectionUtils.isEmpty(finalCardMacList)) {
                        StringBuilder builder = new StringBuilder();
                        cardMacs.forEach(cardMac -> builder.append(cardMac).append(" "));
                        log.warn("Failed to generate card image files : " + builder);
                        return;
                    }
                    List<ConferenceRoomCardsFlushEntity> entities = finalCardMacList.stream().map(cardMac -> ConferenceRoomCardsFlushEntity.builder()
                            .conferenceRoomId(conferenceRoomId).conferenceId(conferenceId).cardMac(cardMac).serId(serId).status(CardRefreshStatusEnum.START.getStatus())
                            .createTime(LocalDateTime.now()).build()).collect(Collectors.toCollection(() -> new ArrayList<>(cardMacs.size())));
                    conferenceRoomCardsFlushMapper.insertList(entities);
                    apBroker.refreshCardPicture(apMac, finalCardMacList, side, serId);
                } catch (Exception ex) {
                    StringBuilder builder = new StringBuilder();
                    builder.append("[");
                    cardMacs.forEach(cardMac -> builder.append(cardMac).append(" "));
                    builder.append("]");
                    log.error("Ap[" + apMac + "] refresh cards" + builder + " picture error", ex);
                }
            });
        }
        log.info("Refresh doorplates picture job1 stopped , conference room id : " + conferenceRoomId + " , conference id : " + conferenceId);
    }
}
