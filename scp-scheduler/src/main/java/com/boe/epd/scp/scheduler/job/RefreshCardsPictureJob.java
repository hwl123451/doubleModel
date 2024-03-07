package com.boe.epd.scp.scheduler.job;

import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.image.engine.EpdCategory;
import com.boe.epd.scp.image.engine.StandardImageGenerator;
import com.boe.epd.scp.repository.bo.card.IdMacBo;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.ConferenceCardsEntity;
import com.boe.epd.scp.repository.entity.ConferenceCardsFlushEntity;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.scheduler.util.CardUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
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
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class RefreshCardsPictureJob extends QuartzJobBean {
    @Resource
    private CardMapper cardMapper;
    @Resource
    private ConferenceCardsMapper conferenceCardsMapper;
    @Resource
    private ConferenceCardsFlushMapper conferenceCardsFlushMapper;
    @Resource
    private TemplateMapper templateMapper;
    @Resource
    private ApBroker apBroker;
    @Resource
    private StandardImageGenerator standardImageGenerator;
    @Value("${application.bin-path}")
    private String binPath;
    @Resource
    TemplateTypeMapper templateTypeMapper;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        JobDataMap jobDataMap = context.getJobDetail().getJobDataMap();
        if (!jobDataMap.containsKey("conferenceId")) {
            log.warn("Refresh cards picture job stopped : conference id not found");
            return;
        }
        Integer conferenceId = jobDataMap.getInt("conferenceId");
        log.info("Refresh cards picture job started : conference id : " + conferenceId);
        List<IdMacBo> idMacBoList = cardMapper.selectIdMacsByConferenceId(conferenceId);
        if (CollectionUtils.isEmpty(idMacBoList)) {
            log.warn("Refresh cards picture job stopped : conference not bound cards, conference id : " + conferenceId);
            return;
        }
        List<String> cardMacList = new ArrayList<>(idMacBoList.size());
        Map<String, String> cardIdMacMap = new HashMap<>(idMacBoList.size());
        idMacBoList.forEach(bo -> {
            cardMacList.add(bo.getMac());
            cardIdMacMap.put(bo.getId(), bo.getMac());
        });
        Map<String, List<LabelEntity>> apCardAllcation = apBroker.getApAllocation(cardMacList);
        if (MapUtils.isEmpty(apCardAllcation)) {
            log.warn("Refresh cards picture job stopped : Cards cannot allocate ap, conference id : " + conferenceId);
            return;
        }
        List<ConferenceCardsEntity> conferenceCardsEntities = conferenceCardsMapper.selectByConferenceId(conferenceId);
        if (CollectionUtils.isEmpty(conferenceCardsEntities)) {
            log.warn("Refresh cards picture job stopped : conference cards not found, conference id : " + conferenceId);
            return;
        }
        Map<String, ConferenceCardsEntity> macConferenceCardsMap =
                conferenceCardsEntities.stream().filter(entity -> cardIdMacMap.containsKey(entity.getCardId())).collect(Collectors.toMap(entity -> cardIdMacMap.get(entity.getCardId()), entity -> entity, (a, b) -> b, () -> new HashMap<>(conferenceCardsEntities.size())));
        TemplateEntity templateEntity = templateMapper.selectByConferenceId(conferenceId);
        if (templateEntity == null) {
            log.warn("Refresh cards picture job stopped : template not found, conference id : " + conferenceId);
            return;
        }
        List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();
        String screenType = templateEntity.getScreenType();
        Integer templateSize = screenType.contains("_") ?
                Integer.parseInt(screenType.split("_")[1]) : Integer.parseInt(screenType);
        //refresh cards picture
        String side = CardUtil.refreshStatus2Side(conferenceCardsEntities.get(0).getFlushStatus());
        String messageId = side + "-" + System.currentTimeMillis() / 1000;
        AtomicInteger index = new AtomicInteger();
        apCardAllcation.forEach((apMac, labelEntities) -> {
            if (CollectionUtils.isEmpty(labelEntities)) {
                log.warn("Failed to generate cards image file : ap not found cards");
                return;
            }
            List<RefreshCardBo> cardBos = new ArrayList<>(labelEntities.size());
            Map<String, LabelEntity> labelEntityMap = new HashMap<>(labelEntities.size());
            for (LabelEntity labelEntity : labelEntities) {
                cardBos.add(RefreshCardBo.builder().mac(labelEntity.getImei()).cardType(labelEntity.getScreenType()).build());
                labelEntityMap.put(labelEntity.getImei(), labelEntity);
            }
            try {
                String serId = apCardAllcation.size() == 1 ?
                        "sc-" + messageId : "sc" + MessageUtils.getMsgPrefix(index.getAndIncrement()) + "-" + messageId;
                List<RefreshCardBo> finalCardBoList = new ArrayList<>(cardBos);
                //generate bin files
                cardBos.forEach(cardBo -> {
                    String cardMac = cardBo.getMac();
                    LabelEntity labelEntity = labelEntityMap.get(cardMac);
                    String cardType = labelEntity.getScreenType();
                    TemplateTypeBo templateTypeBo = templateTypeBoList.stream().filter(o -> o.getCardType().equals(cardType)).findFirst().orElse(null);
                    cardBo.setPackLen(templateTypeBo == null ? 0 : templateTypeBo.getPackLen());
                    if (!standardImageGenerator.generateFromTemplate(templateSize, templateEntity.getBlocks(), templateEntity.getUserId(),
                            macConferenceCardsMap.get(cardMac).getStringBlocks(), templateEntity.getPath(),
                            binPath + File.separator + MacUtils.format(cardMac, true, "") + ".bin",
                            EpdCategory.BLUETOOTH, templateTypeBo)) {
                        finalCardBoList.remove(cardBo);
                        log.warn("Failed to generate card image file : " + cardMac);
                    }
                });
                if (CollectionUtils.isEmpty(finalCardBoList)) {
                    StringBuilder builder = new StringBuilder();
                    cardBos.forEach(cardMac -> builder.append(cardMac).append(" "));
                    log.warn("Failed to generate card image files : " + builder);
                    return;
                }
                List<ConferenceCardsFlushEntity> entities = finalCardBoList.stream().map(cardBo -> ConferenceCardsFlushEntity.builder()
                        .conferenceId(conferenceId).cardMac(cardBo.getMac()).serId(serId).status(CardRefreshStatusEnum.START.getStatus())
                        .createTime(LocalDateTime.now()).build()).collect(Collectors.toCollection(() -> new ArrayList<>(cardBos.size())));
                conferenceCardsFlushMapper.insertList(entities);
                apBroker.refreshCardPicture(apMac, finalCardBoList, side, serId);
            } catch (Exception ex) {
                StringBuilder builder = new StringBuilder();
                builder.append("[");
                cardBos.forEach(cardBo -> builder.append(cardBo.getMac()).append(" "));
                builder.append("]");
                log.error("Ap[" + apMac + "] refresh cards" + builder + " picture error", ex);
            }
        });
        log.info("Refresh cards picture job stopped : conference id : " + conferenceId);
    }
}
