package com.boe.epd.scp.scheduler.job;

import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.device.broker.util.threadpool.ManageableThreadPoolExecutor;
import com.boe.epd.scp.image.engine.ConferenceRoomDoorplateImageGenerator;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.*;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.scheduler.Constants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.joda.time.DateTime;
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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class DailyAutoRefreshDoorplatePictureJob extends QuartzJobBean {
    @Resource
    private ConferenceRoomMapper conferenceRoomMapper;
    @Resource
    private ConferenceMapper conferenceMapper;
    @Resource
    private DoorplateMapper doorplateMapper;
    @Resource
    private CardMapper cardMapper;
    @Resource
    private DoorplateTemplateMapper doorplateTemplateMapper;
    @Resource
    private ConferenceRoomDoorplatesMapper conferenceRoomDoorplatesMapper;
    @Resource
    private ConferenceRoomDoorplateImageGenerator conferenceRoomDoorplateImageGenerator;
    @Resource
    private ApBroker apBroker;
    @Resource
    TemplateTypeMapper templateTypeMapper;
    @Resource
    private ConferenceRoomCardsFlushMapper conferenceRoomCardsFlushMapper;
    @Value("${application.bin-path}")
    private String binPath;

    @Override
    protected void executeInternal(@SuppressWarnings("NullableProblems") JobExecutionContext context) {
        log.info("Daily refresh doorplates picture job started");
        List<Integer> conferenceRoomIds = conferenceRoomDoorplatesMapper.selectAllConferenceRoomIds();
        if (CollectionUtils.isEmpty(conferenceRoomIds)) {
            log.warn("Daily refresh doorplates picture job stopped : conference rooms not bound doorplates");
            return;
        }
        ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(4, 4,
                300L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(50), new ManageableThreadPoolExecutor.TaskThreadFactory());
        int group = conferenceRoomIds.size() / Constants.REFRESH_DOORPLATES_JOBS_PER_GROUP;
        if (conferenceRoomIds.size() % Constants.REFRESH_DOORPLATES_JOBS_PER_GROUP != 0) {
            ++group;
        }
        List<Integer> conferenceRoomIdGroup;
        for (int i = 0; i < group; i++) {
            if (i == group - 1) {
                conferenceRoomIdGroup = conferenceRoomIds.subList(i * Constants.REFRESH_DOORPLATES_JOBS_PER_GROUP
                        , conferenceRoomIds.size());
            } else {
                conferenceRoomIdGroup = conferenceRoomIds.subList(i * Constants.REFRESH_DOORPLATES_JOBS_PER_GROUP
                        , (i + 1) * Constants.REFRESH_DOORPLATES_JOBS_PER_GROUP);
            }
            asyncRefresh(conferenceRoomIdGroup, threadPoolExecutor);
        }
        log.info("Daily refresh doorplates picture job stopped");
    }

    private void asyncRefresh(List<Integer> conferenceRoomIds, ThreadPoolExecutor executor) {
        List<CompletableFuture<?>> taskFutures = conferenceRoomIds.stream()
                .map(GenerateDoorplatePictureTask::new)
                .map(task -> CompletableFuture.runAsync(task, executor))
                .collect(Collectors.toCollection(() -> new ArrayList<>(conferenceRoomIds.size())));
        CompletableFuture.allOf(taskFutures.toArray(new CompletableFuture[0])).join();
    }

    private class GenerateDoorplatePictureTask implements Runnable {

        private final Integer conferenceRoomId;

        public GenerateDoorplatePictureTask(Integer conferenceRoomId) {
            this.conferenceRoomId = conferenceRoomId;
        }

        @Override
        public void run() {
            try {
                log.info("Generate doorplate picture task started , conference room id : " + conferenceRoomId);
                ConferenceRoomEntity conferenceRoomEntity = conferenceRoomMapper.selectById(conferenceRoomId);
                if (conferenceRoomEntity == null) {
                    log.warn("Generate doorplate picture task stopped : conference room not found, conference room id : " + conferenceRoomId);
                    return;
                }
                List<DoorplateEntity> doorplateEntities =
                        doorplateMapper.selectByConferenceRoomId(conferenceRoomId);
                List<CardEntity> cardEntities = cardMapper.selectByConferenceRoomId(conferenceRoomId);
                if (CollectionUtils.isEmpty(doorplateEntities)
                        && CollectionUtils.isEmpty(cardEntities)) {
                    log.warn("Generate doorplate picture task stopped : conference room not bound doorplates, conference room id : " + conferenceRoomId);
                    return;
                }
                List<DoorplateTemplateEntity> doorplateTemplateEntities = doorplateTemplateMapper.listByRoomId(conferenceRoomId);
                if (CollectionUtils.isEmpty(doorplateTemplateEntities)) {
                    log.warn("Generate doorplate picture task stopped : template not found, conference room id : " + conferenceRoomId);
                    return;
                }
                List<ConferenceEntity> conferenceEntities = conferenceMapper.selectFutureByConferenceRoomAndTime(conferenceRoomId,
                        DateTime.now().toDate(),
                        DateTime.now().withTimeAtStartOfDay().plusHours(24).toDate());
                DoorplateTemplateEntity doorplateTemplateEntity = doorplateTemplateEntities.get(0);
                if (CollectionUtils.isEmpty(conferenceEntities) && doorplateTemplateEntities.size() >= 2) {
                    doorplateTemplateEntity = doorplateTemplateEntities.get(1);
                }
                Integer templateSize = Integer.parseInt(doorplateTemplateEntity.getScreenType().replace(".", ""));
                DoorplateTemplateEntity finalDoorplateTemplateEntity = doorplateTemplateEntity;
                //generate doorplates refreshing pictures
                doorplateEntities.forEach(doorplateEntity -> {
                    String imgPath = binPath + File.separator + "doorplate" + File.separator
                            + MacUtils.format(doorplateEntity.getMac(), true, "") + File.separator
                            + "schedule" + File.separator + conferenceRoomId + ".bin";
                    try {
                        TemplateTypeBo templateTypeBo = TemplateTypeBo.builder()
                                .compressVer(0)
                                .colorValue("[{\"name\":\"白色;White\",\"value\":-1},{\"name\":\"黑色;Black\",\"value\":-16777216},{\"name\":\"红色;Red\",\"value\":-65536}]")
                                .build();
                        if (!conferenceRoomDoorplateImageGenerator.generate(templateSize, finalDoorplateTemplateEntity.getBlocks(),
                                finalDoorplateTemplateEntity.getUserId(), doorplateEntity,
                                conferenceRoomEntity, conferenceEntities, null,
                                finalDoorplateTemplateEntity.getPath(), imgPath, templateTypeBo)) {
                            log.warn("Failed to generate doorplate image file : " + doorplateEntity.getMac());
                        }
                    } catch (Exception ex) {
                        log.error("Generate doorplate " + doorplateEntity.getMac() + " picture task error", ex);
                    }
                });
                //generate cards refreshing pictures
                if (CollectionUtils.isNotEmpty(cardEntities)) {
                    List<String> macList = new ArrayList<>(cardEntities.size());
                    Map<String, CardEntity> macEntityMap = new HashMap<>(cardEntities.size());
                    cardEntities.forEach(entity -> {
                        macList.add(entity.getMac());
                        macEntityMap.put(entity.getMac(), entity);
                    });
                    Map<String, List<LabelEntity>> apCardAllocation = apBroker.getApAllocation(macList);
                    if (MapUtils.isEmpty(apCardAllocation)) {
                        log.warn("Generate card doorplate picture task stopped : conference room not bound ap, conference room id : " + conferenceRoomId);
                        return;
                    }
                    List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();
                    String side = "ab";
                    String messageId = side + "-" + System.currentTimeMillis() / 1000;
                    AtomicInteger index = new AtomicInteger();
                    apCardAllocation.forEach((apMac, labelEntityList) -> {
                        List<RefreshCardBo> cardBos = new ArrayList<>(labelEntityList.size());
                        Map<String, LabelEntity> labelEntityMap = new HashMap<>(labelEntityList.size());
                        for (LabelEntity labelEntity : labelEntityList) {
                            cardBos.add(RefreshCardBo.builder().mac(labelEntity.getImei()).cardType(labelEntity.getScreenType()).build());
                            labelEntityMap.put(labelEntity.getImei(), labelEntity);
                        }
                        try {
                            String serId = apCardAllocation.size() == 1 ?
                                    "sd-" + messageId : "sd" + MessageUtils.getMsgPrefix(index.getAndIncrement()) + "-" + messageId;
                            List<RefreshCardBo> finalCardBoList = new ArrayList<>(cardBos);
                            //generate bin files
                            cardBos.forEach(cardBo -> {
                                String cardMac = cardBo.getMac();
                                LabelEntity labelEntity = labelEntityMap.get(cardMac);
                                String cardType = labelEntity.getScreenType();
                                TemplateTypeBo templateTypeBo = templateTypeBoList.stream().filter(o -> o.getCardType().equals(cardType)).findFirst().orElse(null);
                                cardBo.setPackLen(templateTypeBo == null ? 0 : templateTypeBo.getPackLen());
                                if (!conferenceRoomDoorplateImageGenerator.generate(templateSize,
                                        finalDoorplateTemplateEntity.getBlocks(), finalDoorplateTemplateEntity.getUserId(),
                                        macEntityMap.get(cardMac), conferenceRoomEntity, conferenceEntities, null,
                                        finalDoorplateTemplateEntity.getPath(),
                                        binPath + File.separator + MacUtils.format(cardMac, true, "") + ".bin", templateTypeBo)) {
                                    finalCardBoList.remove(cardBo);
                                    log.warn("Failed to generate card image file : " + cardMac);
                                }
                            });
                            if (CollectionUtils.isEmpty(finalCardBoList)) {
                                StringBuilder builder = new StringBuilder();
                                cardBos.forEach(cardBo -> builder.append(cardBo.getMac()).append(" "));
                                log.warn("Failed to generate card image files : " + builder);
                                return;
                            }
                            List<ConferenceRoomCardsFlushEntity> entities = finalCardBoList.stream().map(cardBo -> ConferenceRoomCardsFlushEntity.builder()
                                    .conferenceRoomId(conferenceRoomId).conferenceId(0).cardMac(cardBo.getMac()).serId(serId).status(CardRefreshStatusEnum.START.getStatus())
                                    .createTime(LocalDateTime.now()).build()).collect(Collectors.toCollection(() -> new ArrayList<>(cardBos.size())));
                            conferenceRoomCardsFlushMapper.insertList(entities);
                            apBroker.refreshCardPicture(apMac, finalCardBoList, side, serId);
                        } catch (Exception ex) {
                            StringBuilder builder = new StringBuilder();
                            builder.append("[");
                            cardBos.forEach(cardBo -> builder.append(cardBo.getMac()).append(" "));
                            builder.append("]");
                            log.error("Ap[" + apMac + "] refresh cards" + builder + " picture error", ex);
                        }
                    });
                }
                log.info("Generate doorplate picture task stopped , conference room id : " + conferenceRoomId);
            } catch (Exception ex) {
                log.error("Generate doorplate picture task error", ex);
            }
        }
    }
}
