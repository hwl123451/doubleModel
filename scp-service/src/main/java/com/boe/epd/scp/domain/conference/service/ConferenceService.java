package com.boe.epd.scp.domain.conference.service;

import com.boe.epd.scp.application.assembler.ConferenceAssembler;
import com.boe.epd.scp.application.criteria.ConferenceCardCriteria;
import com.boe.epd.scp.application.criteria.ConferenceCriteria;
import com.boe.epd.scp.application.criteria.ConferenceTemplateAndCardsCriteria;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.conference.beans.ConferenceStatusAble;
import com.boe.epd.scp.domain.conference.convert.ConferenceConverter;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.TimeUtils;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.bo.conference.ConferenceBo;
import com.boe.epd.scp.repository.bo.conference.ConferenceBookingBo;
import com.boe.epd.scp.repository.bo.conference.ConferenceListBo;
import com.boe.epd.scp.repository.entity.ConferenceBookingEntity;
import com.boe.epd.scp.repository.entity.ConferenceCardsEntity;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.enums.ConferenceBookingStatusEnum;
import com.boe.epd.scp.repository.mapper.ConferenceBookingMapper;
import com.boe.epd.scp.repository.mapper.ConferenceCardsMapper;
import com.boe.epd.scp.repository.mapper.ConferenceMapper;
import com.boe.epd.scp.repository.qo.ConferenceListQo;
import com.boe.epd.scp.scheduler.ConferenceCardScheduler;
import com.boe.epd.scp.scheduler.ConferenceRoomDoorplateScheduler;
import com.boe.epd.scp.scheduler.ScheduleException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author: caoxuhao
 * @Date: 2022/1/14 11:01
 */
@Service
@Slf4j
public class ConferenceService {

    @Autowired
    private ConferenceMapper conferenceMapper;

    @Autowired
    private ConferenceBookingMapper conferenceBookingMapper;

    @Autowired
    private ConferenceCardsMapper conferenceCardsMapper;

    @Autowired
    private ConferenceCardScheduler conferenceCardScheduler;

    @Autowired
    private ConferenceRoomDoorplateScheduler conferenceRoomDoorplateScheduler;

    /**
     * 根据开始结束时间和会议预约状态，计算会议状态
     *
     * @param conferenceBookingStatus
     * @param startTime
     * @param endTime
     * @return
     */
    private static String getStatus(int conferenceBookingStatus, LocalDateTime startTime, LocalDateTime endTime, LocalDateTime now) {
        //取消
        if (conferenceBookingStatus == ConferenceBookingStatusEnum.CANCEL.getCode()) {
            return ConferenceBookingStatusEnum.CANCEL.getMessage();
        }

        if (now.isBefore(startTime)) {
            return "未开始";
        } else if (now.isAfter(endTime)) {
            return "已结束";
        } else {
            return "进行中";
        }
    }

    public static String changeStartAndEnd2Time(LocalDateTime start, LocalDateTime end) {
        return TimeUtils.formatLocalDateTime(start, "MM-dd HH:mm")
                + " - " + TimeUtils.formatLocalDateTime(end, "HH:mm");
    }

    /**
     * 插入会议表
     *
     * @param criteria
     * @return
     */
    public int addConference(ConferenceCriteria criteria) {
        ConferenceEntity entity = ConferenceAssembler.INSTANCE.convert2Entity(criteria);
        entity.setCreateTime(LocalDateTime.now());
        entity.setCreateBy(RequestHeaderContextHolder.getUserName());
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        conferenceMapper.insert(entity);
        return entity.getId();
    }

    /**
     * 时间段内是否已存在会议
     *
     * @param startTime
     * @param endTime
     * @param roomId
     * @return
     */
    public boolean checkExistConference(Date startTime, Date endTime, Integer roomId) {
        return conferenceMapper.existConference(roomId, startTime, endTime) > 0;
    }

    /**
     * 插入会议预约表
     *
     * @param conferenceId
     * @return
     */
    public int addConferenceBooking(Integer conferenceId) {
        ConferenceBookingEntity entity = ConferenceBookingEntity.builder().
                conferenceId(conferenceId).createTime(LocalDateTime.now()).build();
        conferenceBookingMapper.insert(entity);
        return entity.getId();
    }

    /**
     * 绑定蓝牙模板和会议
     *
     * @param conferenceId
     * @param templateId
     * @return
     */
    public void bindTemplate(int conferenceId, String templateId, Integer preFlushTime) {

        if (StringUtils.isEmpty(templateId)) {
            return;
        }

        if (preFlushTime != null) {
            ConferenceEntity conference = conferenceMapper.selectById(conferenceId);
            LocalDateTime startTime = conference.getStartTime();
            if (!LocalDateTime.now().isBefore(startTime.minusMinutes(preFlushTime))) {
                throw new BusinessException(ResultCode.CONFERENCE_PER_FLUSH_TIME_ERROR);
            }
        }

        ConferenceBookingEntity entity = ConferenceBookingEntity.builder().
                conferenceId(conferenceId).templateId(templateId).preFlushTime(preFlushTime).build();

        boolean res = false;
        try {
            res = conferenceBookingMapper.updateTemplate(entity) > 0;
        } catch (Exception e) {
            log.error("更新模板错误:{}", e);
            throw new BusinessException(ResultCode.CONFERENCE_UPDATE_TEMPLATE_ERROR);
        }

        if (!res) {
            throw new BusinessException(ResultCode.CONFERENCE_UPDATE_TEMPLATE_ERROR);
        }
    }

    /**
     * 绑定蓝牙桌牌和会议
     *
     * @param conferenceId
     * @param cards
     * @return
     */
    public void bindCards(int conferenceId, List<ConferenceCardCriteria> cards) {

        if (CollectionUtils.isEmpty(cards)) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        List<ConferenceCardsEntity> list = ConferenceConverter.INSTANCE.convertConferenceCardsList(cards);
        for (ConferenceCardsEntity entity : list) {
            entity.setCreateTime(now);
            entity.setConferenceId(conferenceId);
            if (conferenceCardsMapper.insert(entity) <= 0) {
                throw new BusinessException(ResultCode.CONFERENCE_CARDS_BIND_ERROR);
            }
        }
    }

    public void scheduleRefreshDoorplate(int conferenceId, int roomId, Date startTime, Date endTime) {
        //刷门牌
        long start = startTime.getTime();
        long end = endTime.getTime();
        long refreshingIntervalMillis = 10 * 60 * 1000;

        long now = System.currentTimeMillis();
        if (start < now) {
            throw new BusinessException(ResultCode.CONFERENCE_DOORPLATE_FLUSH_BEFORE_NOW_ERROR);
        } else if ((start - refreshingIntervalMillis) < now) {
            //当前时间已经 > 会议前10分钟了, 则提前刷新时间改为0
            refreshingIntervalMillis = 0;
        }

        try {
            conferenceRoomDoorplateScheduler.refreshDoorplatePicture(conferenceId, roomId, start, end,
                    refreshingIntervalMillis, 60000L);
        } catch (ScheduleException e) {
            log.error("下发门牌刷新任务失败:", e);
            throw new BusinessException(ResultCode.CONFERENCE_DOORPLATE_FLUSH_TASK_ERROR);
        }
    }

    public void refreshDoorplateImmediately(int roomId) {
        try {
            conferenceRoomDoorplateScheduler.refreshDoorplatePictureNow(roomId);
        } catch (ScheduleException e) {
            log.error("下发门牌刷新任务失败:", e);
            throw new BusinessException(ResultCode.CONFERENCE_DOORPLATE_FLUSH_TASK_ERROR);
        }
    }

    public void scheduleRefreshCardsPicture(ConferenceTemplateAndCardsCriteria criteria, int conferenceId) {

        //刷蓝牙
        Integer preFlushTime = criteria.getPreFlushTime();
        if (preFlushTime == null) {
            preFlushTime = 10;
        }
        long preFlushMs = preFlushTime * 60 * 1000;
        ConferenceEntity entity = conferenceMapper.selectById(conferenceId);
        try {
            conferenceCardScheduler.refreshCardsPicture(conferenceId,
                    entity.getStartTime().toInstant(ZoneOffset.of("+8")).toEpochMilli(), preFlushMs);
        } catch (ScheduleException e) {
            log.error("下发蓝牙刷新任务失败:", e);
            throw new BusinessException(ResultCode.CONFERENCE_CARDS_FLUSH_TASK_ERROR);
        }

    }

    public void unscheduleConference(int conferenceId) {
        try {
            //取消蓝牙
            conferenceCardScheduler.cancelConference(conferenceId);

            //取消wifi
            ConferenceEntity conferenceEntity = conferenceMapper.selectById(conferenceId);
            Integer roomId = conferenceEntity.getRoomId();
            conferenceRoomDoorplateScheduler.cancelConference(roomId, conferenceId);

        } catch (ScheduleException e) {
            log.error("取消蓝牙刷新任务失败:", e);
            throw new BusinessException(ResultCode.CONFERENCE_CARDS_FLUSH_TASK_CANCEL_ERROR);
        }
    }

    public List<ConferenceBo> getConferences(String userId, Date startTime, Date endTime) {
        List<ConferenceBo> list = conferenceMapper.selectByTimeAndUserId(userId, startTime, endTime);
        return CollectionUtils.isEmpty(list) ? Lists.newArrayListWithCapacity(0) : list;
    }

    /**
     * 补会议状态数据
     *
     * @param list
     * @param conferenceIds
     */
    public void dualWithStatus(List list, List<Integer> conferenceIds) {

        LocalDateTime now = LocalDateTime.now();

        //获取会议预约状态
        Map<Integer, Integer> map = getBookingsStatusByConferenceIds(conferenceIds);

        for (Object o : list) {

            if (!(o instanceof ConferenceStatusAble)) {
                continue;
            }

            ConferenceStatusAble bo = (ConferenceStatusAble) o;
            Integer id = bo.getConferenceId();
            Integer bookingStatus = map.get(id);

            //计算会议状态
            String status = getStatus(bookingStatus, bo.getStartTime(), bo.getEndTime(), now);
            bo.setStatus(status);
        }
    }

    public List<ConferenceListBo> getByTime(ConferenceListQo qo) {
        List<ConferenceListBo> list = conferenceMapper.selectByTime(qo);
        return CollectionUtils.isEmpty(list) ? Lists.newArrayListWithCapacity(0) : list;
    }

    /**
     * 是否有正在运行的会议
     *
     * @param roomId
     * @return
     */
    public boolean hasRunningConference(int roomId) {
        return conferenceMapper.countByRoomIdAndTime(roomId) > 0;
    }

    /**
     * 根据会议id列表获取会议预约状态
     *
     * @param conferenceIds
     * @return key:conferenceId val:status
     */
    private Map<Integer, Integer> getBookingsStatusByConferenceIds(List<Integer> conferenceIds) {
        List<ConferenceBookingBo> list = conferenceBookingMapper.selectStatusByConferenceIds(conferenceIds);
        if (CollectionUtils.isEmpty(list))
            return new HashMap<>(0);
        return list.stream().collect(Collectors.toMap(ConferenceBookingBo::getConferenceId, ConferenceBookingBo::getStatus));
    }
}
