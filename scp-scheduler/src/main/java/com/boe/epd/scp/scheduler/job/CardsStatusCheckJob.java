package com.boe.epd.scp.scheduler.job;

import com.boe.epd.scp.repository.mapper.CardMapper;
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
public class CardsStatusCheckJob extends QuartzJobBean {
    @Resource
    private CardMapper cardMapper;

    @Override
    protected void executeInternal(JobExecutionContext context) {
//        log.info("Cards status check job started");
//        LocalDateTime checkpointTime = LocalDateTime.now().minus(15, ChronoUnit.MINUTES);
//        cardMapper.updateStatusByReportTime("offline", checkpointTime, "<");
//        log.info("Cards status check job stopped");
    }
}
