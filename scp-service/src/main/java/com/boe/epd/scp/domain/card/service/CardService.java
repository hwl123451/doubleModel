package com.boe.epd.scp.domain.card.service;

import com.boe.epd.scp.application.criteria.CardCriteria;
import com.boe.epd.scp.domain.card.converter.CardConverter;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.mapper.CardMapper;
import com.boe.epd.scp.repository.mapper.DoorplateMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import com.boe.epd.scp.scheduler.Constants;
import com.boe.epd.scp.scheduler.QuartzSchedulerAdapter;
import com.boe.epd.scp.scheduler.job.CardsStatusCheckJob;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Collections;

/**
 * @author JessieLzx
 * @since 2022/1/24
 */
@Service
@Slf4j
public class CardService {

    @Autowired
    private CardMapper cardMapper;

    @Autowired
    private MeetingMapper meetingMapper;

    @Autowired
    private Sequence sequence;

    @Autowired
    private QuartzSchedulerAdapter quartzSchedulerAdapter;
    @Value("${application.job.cards-status-check-cron}")
    private String cardsStatusCheckCron;

    @Autowired
    private DoorplateMapper doorplateMapper;

//    @PostConstruct
    public void cardsStatusCheck() {
        try {
            quartzSchedulerAdapter.scheduleCronJob(Constants.CARDS_STATUS_CHECK_JOB,
                    Constants.CARDS_JOB_GROUP, CardsStatusCheckJob.class,
                    Collections.emptyMap(), cardsStatusCheckCron, true);
        } catch (Exception ex) {
            log.error("Schedule cards status check job error", ex);
        }
    }


    public int add(CardCriteria criteria) {
        //校验mac地址
        String regex = "^[A-F0-9]{2}(\\s[A-F0-9]{2}){5}$";
        if (!criteria.getMac().matches(regex) || criteria.getMac().length() != 17) {
            throw new BusinessException(ResultCode.CARD_MAC_FORMAT_WRONG);
        }
        //检查数据库里有没有相同的mac地址存在
        CardEntity card = cardMapper.getCardByMac(criteria.getMac());
        if (card != null) {
            throw new BusinessException(ResultCode.CARD_ADD_FAIL_DUPLICATE_MAC);
        }
        CardEntity entity = CardConverter.INSTANCE.convertToEntity(criteria);
        entity.setId("h" + sequence.nextId());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        cardMapper.insert(entity);
        return 1;
    }

    public void update(CardCriteria criteria) {
        CardEntity entity = CardConverter.INSTANCE.convertToEntity(criteria);
        int res = cardMapper.update(entity);
        //双模同步更新doorplate表
        String mac = criteria.getMac();
        String name = criteria.getName();
        DoorplateEntity doorplateEntity = doorplateMapper.selectByMac(mac);
        String userId = RequestHeaderContextHolder.getUserId();
        if (doorplateEntity != null) {
            doorplateMapper.update(doorplateEntity.getId(), name, userId);
        }
        // 维护蓝牙刷新
        if (res > 0) {
            MeetingCardsEntity meetingCards = MeetingCardsEntity.builder()
                    .cardId(criteria.getId())
                    .cardMac(criteria.getMac())
                    .cardName(criteria.getName())
                    .build();
            meetingMapper.updateMeetingCardsByCondition(meetingCards);
        }
    }
}
