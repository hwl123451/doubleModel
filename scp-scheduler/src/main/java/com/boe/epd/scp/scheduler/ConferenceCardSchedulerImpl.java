package com.boe.epd.scp.scheduler;

import com.boe.epd.scp.repository.mapper.ConferenceCardsMapper;
import com.boe.epd.scp.scheduler.job.RefreshCardsPictureJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.quartz.SchedulerException;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class ConferenceCardSchedulerImpl implements ConferenceCardScheduler {
    @Resource
    private ConferenceCardsMapper conferenceCardsMapper;
    @Resource
    private QuartzSchedulerAdapter quartzSchedulerAdapter;

    @Override
    public void refreshCardsPicture(Integer conferenceId, Long conferenceStartTimestamp,
                                    Long refreshingIntervalMillisBeforeConference) throws ScheduleException {
        if (conferenceId == null) {
            throw new IllegalArgumentException("Conference id must not be null");
        }
        if (conferenceStartTimestamp == null) {
            throw new IllegalArgumentException("Conference start timestamp must not be null");
        }
        refreshingIntervalMillisBeforeConference = refreshingIntervalMillisBeforeConference == null ?
                Constants.DEFAULT_CARDS_REFRESHING_INTERVAL_MILLIS_BEFORE_CONFERENCE : refreshingIntervalMillisBeforeConference;
        long refreshingTimestamp = conferenceStartTimestamp - refreshingIntervalMillisBeforeConference;
        if (refreshingTimestamp < System.currentTimeMillis() + Constants.MIN_CARDS_REFRESHING_INTERVAL) {
            throw new IllegalArgumentException("Cards refreshing time is invalid, " +
                    "conference start timestamp : " + conferenceStartTimestamp +
                    ", refreshing interval before conference : " + refreshingIntervalMillisBeforeConference +
                    ", current timestamp : " + System.currentTimeMillis());
        }
        if (CollectionUtils.isEmpty(conferenceCardsMapper.selectCardIdsByConferenceId(conferenceId))) {
            log.warn("Not found cards in conference : " + conferenceId);
            return;
        }
        cancelConference(conferenceId);
        Date triggerStartTime = new DateTime(refreshingTimestamp).toDate();
        Map<Object, Object> jobDataMap = new HashMap<>(1);
        jobDataMap.put("conferenceId", String.valueOf(conferenceId));
        try {
            quartzSchedulerAdapter.scheduleJob(Constants.REFRESH_CARDS_PICTURE_JOB,
                    Constants.CONFERENCE_JOB_GROUP_PREFIX + conferenceId, RefreshCardsPictureJob.class,
                    jobDataMap, triggerStartTime, true);
            log.info("Schedule to refresh cards picture conference : " + conferenceId);
        } catch (SchedulerException ex) {
            log.error("Schedule to refresh cards picture error : " + conferenceId, ex);
            throw new ScheduleException(ex);
        }
    }

    @Override
    public void cancelConference(Integer conferenceId) throws ScheduleException {
        if (conferenceId == null) {
            throw new IllegalArgumentException("Conference id must not be null");
        }
        try {
            if (quartzSchedulerAdapter.deleteJobs(
                    Constants.CONFERENCE_JOB_GROUP_PREFIX + conferenceId)) {
                log.info("Cancel conference : " + conferenceId);
            }
        } catch (SchedulerException ex) {
            log.error("Cancel conference error : " + conferenceId, ex);
            throw new ScheduleException(ex);
        }
    }
}
