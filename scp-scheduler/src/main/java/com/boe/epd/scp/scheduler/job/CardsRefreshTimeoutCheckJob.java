package com.boe.epd.scp.scheduler.job;

import com.boe.epd.scp.repository.mapper.ConferenceCardsFlushMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.scheduling.quartz.QuartzJobBean;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class CardsRefreshTimeoutCheckJob extends QuartzJobBean {
    @Resource
    private MeetingMapper meetingMapper;
    @Resource
    private ConferenceCardsFlushMapper conferenceCardsFlushMapper;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        log.info("Cards refresh timeout check job started");
        LocalDateTime checkpointTime = LocalDateTime.now().minus(15, ChronoUnit.MINUTES);
        meetingMapper.updateMeetingCardsStatusByTimeout("ng", checkpointTime, "<");
        conferenceCardsFlushMapper.updateStatusByTimeout("ng", checkpointTime, "<");
        log.info("Cards refresh timeout check job stopped");
    }
}
