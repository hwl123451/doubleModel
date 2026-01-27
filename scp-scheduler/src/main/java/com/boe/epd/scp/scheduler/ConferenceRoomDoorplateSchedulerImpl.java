package com.boe.epd.scp.scheduler;

import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.mapper.ConferenceMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomCardsMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomDoorplatesMapper;
import com.boe.epd.scp.scheduler.job.DailyAutoRefreshDoorplatePictureJob;
import com.boe.epd.scp.scheduler.job.RefreshDoorplatePictureJob0;
import com.boe.epd.scp.scheduler.job.RefreshDoorplatePictureJob1;
import com.boe.epd.scp.scheduler.job.RefreshDoorplatePictureJob2;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.LocalDateTime;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class ConferenceRoomDoorplateSchedulerImpl implements ConferenceRoomDoorplateScheduler {
    @Resource
    private ConferenceRoomDoorplatesMapper conferenceRoomDoorplatesMapper;
    @Resource
    private ConferenceRoomCardsMapper conferenceRoomCardsMapper;
    @Resource
    private ConferenceMapper conferenceMapper;
    @Resource
    private QuartzSchedulerAdapter quartzSchedulerAdapter;
    @Value("${application.job.daily-refresh-doorplate-cron}")
    private String dailyRefreshDoorplateCron;

   // @PostConstruct
    public void dailyAutoRefreshDoorplatePicture() {
        try {
            quartzSchedulerAdapter.scheduleCronJob(Constants.DAILY_REFRESH_DOORPLATES_PICTURE_JOB,
                    Constants.DAILY_JOB_GROUP, DailyAutoRefreshDoorplatePictureJob.class,
                    Collections.emptyMap(), dailyRefreshDoorplateCron, true);
        } catch (Exception ex) {
            log.error("Daily auto refresh doorplate picture error", ex);
        }
    }

    @Override
    public void refreshDoorplatePicture(Integer conferenceId, Integer conferenceRoomId,
                                        Long conferenceStartTimestamp,
                                        Long conferenceEndTimestamp,
                                        Long refreshingIntervalMillisBeforeConferenceStart,
                                        Long refreshingIntervalMillisBeforeConferenceEnd) throws ScheduleException {
        if (conferenceId == null) {
            throw new IllegalArgumentException("Conference id must not be null");
        }
        if (conferenceRoomId == null) {
            throw new IllegalArgumentException("Conference room id must not be null");
        }
        if (conferenceStartTimestamp == null) {
            throw new IllegalArgumentException("Conference start timestamp must not be null");
        }
        if (conferenceEndTimestamp == null) {
            throw new IllegalArgumentException("Conference end timestamp must not be null");
        }
        if (conferenceEndTimestamp - conferenceStartTimestamp < Constants.MIN_CONFERENCE_PERIOD) {
            throw new IllegalArgumentException("Conference period is invalid : " +
                    new DateTime(conferenceStartTimestamp) + "-" + new DateTime(conferenceEndTimestamp));
        }
        refreshingIntervalMillisBeforeConferenceStart = refreshingIntervalMillisBeforeConferenceStart == null ?
                Constants.DEFAULT_DOORPLATES_REFRESHING_INTERVAL_MILLIS_BEFORE_CONFERENCE_START : refreshingIntervalMillisBeforeConferenceStart;
        refreshingIntervalMillisBeforeConferenceEnd = refreshingIntervalMillisBeforeConferenceEnd == null ?
                Constants.DEFAULT_DOORPLATES_REFRESHING_INTERVAL_MILLIS_BEFORE_CONFERENCE_END : refreshingIntervalMillisBeforeConferenceEnd;
        long refreshingTimestampBeforeConferenceStart = conferenceStartTimestamp - refreshingIntervalMillisBeforeConferenceStart;
        if (refreshingTimestampBeforeConferenceStart <
                System.currentTimeMillis() + Constants.MIN_DOORPLATES_REFRESHING_INTERVAL) {
            throw new IllegalArgumentException("Doorplates refreshing time is invalid, " +
                    "conference start timestamp : " + conferenceStartTimestamp +
                    ", refreshing interval before conference : " + refreshingTimestampBeforeConferenceStart +
                    ", current timestamp : " + System.currentTimeMillis());
        }
        long refreshingTimestampBeforeConferenceEnd = conferenceEndTimestamp - refreshingIntervalMillisBeforeConferenceEnd;
        String job1Name = Constants.REFRESH_DOORPLATES_PICTURE_JOB1_PREFIX + conferenceId;
        Date trigger1StartTime = new DateTime(refreshingTimestampBeforeConferenceStart).toDate();
        String job2Name = Constants.REFRESH_DOORPLATES_PICTURE_JOB2_PREFIX + conferenceId;
        Date trigger2StartTime = new DateTime(refreshingTimestampBeforeConferenceEnd).toDate();
        Map<Object, Object> jobDataMap = new HashMap<>(2);
        jobDataMap.put("conferenceId", String.valueOf(conferenceId));
        jobDataMap.put("conferenceRoomId", String.valueOf(conferenceRoomId));
        try {
            quartzSchedulerAdapter.scheduleJob(job1Name,
                    Constants.CONFERENCEROOM_JOB_GROUP_PREFIX + conferenceRoomId, RefreshDoorplatePictureJob1.class,
                    jobDataMap, trigger1StartTime, true);
            quartzSchedulerAdapter.scheduleJob(job2Name,
                    Constants.CONFERENCEROOM_JOB_GROUP_PREFIX + conferenceRoomId, RefreshDoorplatePictureJob2.class,
                    jobDataMap, trigger2StartTime, true);
            log.info("Schedule to refresh doorplate picture , conference room id : " + conferenceRoomId + " , conference id : " + conferenceId);
        } catch (SchedulerException ex) {
            log.error("Schedule to refresh doorplate picture error , conference room id : " + conferenceRoomId + " , conference id : " + conferenceId, ex);
            throw new ScheduleException(ex);
        }
    }

    @Override
    public void refreshDoorplatePictureNow(Integer conferenceRoomId) throws ScheduleException {
        if (conferenceRoomId == null) {
            throw new IllegalArgumentException("Conference room id must not be null");
        }
        if (CollectionUtils.isEmpty(conferenceRoomDoorplatesMapper.selectDoorplateIdsByConferenceRoomId(conferenceRoomId))
                && CollectionUtils.isEmpty(conferenceRoomCardsMapper.selectCardIdsByConferenceRoomId(conferenceRoomId))) {
            log.warn("Not found doorplates in conference room : " + conferenceRoomId);
            return;
        }
        String jobName = Constants.REFRESH_DOORPLATES_PICTURE_JOB0_PREFIX;
        Date triggerTime = LocalDateTime.now().plusSeconds(10).toDate();
        Map<Object, Object> jobDataMap = new HashMap<>(1);
        jobDataMap.put("conferenceRoomId", String.valueOf(conferenceRoomId));
        try {
            quartzSchedulerAdapter.scheduleJob(jobName,
                    Constants.CONFERENCEROOM_JOB_GROUP_PREFIX + conferenceRoomId, RefreshDoorplatePictureJob0.class,
                    jobDataMap, triggerTime, true);
            log.info("Refresh doorplate picture immediately, conference room id : " + conferenceRoomId);
        } catch (SchedulerException ex) {
            log.error("Refresh doorplate picture immediately error , conference room id : " + conferenceRoomId, ex);
            throw new ScheduleException(ex);
        }
    }

    @Override
    public void removeConferenceRoom(Integer conferenceRoomId) throws ScheduleException {
        if (conferenceRoomId == null) {
            throw new IllegalArgumentException("Conference room id must not be null");
        }
        List<ConferenceEntity> conferenceEntities = conferenceMapper.selectByConferenceRoom(conferenceRoomId);
        if (CollectionUtils.isNotEmpty(conferenceEntities)) {
            conferenceEntities.forEach(conferenceEntity -> {
                try {
                    cancelConference(conferenceRoomId, conferenceEntity.getId());
                } catch (ScheduleException e) {
                    log.error("Cancel conference error : " + conferenceEntity.getId() + " , " + conferenceRoomId, e);
                }
            });
        }
        try {
            if (quartzSchedulerAdapter.deleteJobs(
                    Constants.CONFERENCEROOM_JOB_GROUP_PREFIX + conferenceRoomId)) {
                log.info("Remove conference room : " + conferenceRoomId);
            }
        } catch (SchedulerException ex) {
            log.error("Remove conference room error : " + conferenceRoomId, ex);
            throw new ScheduleException(ex);
        }
    }

    @Override
    public void cancelConference(Integer conferenceRoomId, Integer conferenceId) throws ScheduleException {
        if (conferenceRoomId == null) {
            throw new IllegalArgumentException("Conference room id must not be null");
        }
        if (conferenceId == null) {
            throw new IllegalArgumentException("Conference id must not be null");
        }
        String job1Name = Constants.REFRESH_DOORPLATES_PICTURE_JOB1_PREFIX + conferenceId;
        String job2Name = Constants.REFRESH_DOORPLATES_PICTURE_JOB2_PREFIX + conferenceId;
        try {
            if (quartzSchedulerAdapter.deleteJobIfExists(
                    job1Name,
                    Constants.CONFERENCEROOM_JOB_GROUP_PREFIX + conferenceRoomId)) {
                log.info("Cancel conference : " + conferenceId + " , " + conferenceRoomId + " , " + job1Name);
            }
            if (quartzSchedulerAdapter.deleteJobIfExists(
                    job2Name,
                    Constants.CONFERENCEROOM_JOB_GROUP_PREFIX + conferenceRoomId)) {
                log.info("Cancel conference : " + conferenceId + " , " + conferenceRoomId + " , " + job2Name);
            }
        } catch (SchedulerException ex) {
            log.error("Cancel conference error : " + conferenceId + " , " + conferenceRoomId, ex);
            throw new ScheduleException(ex);
        }
    }
}
