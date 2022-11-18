package com.boe.epd.scp.scheduler;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.quartz.*;
import org.quartz.impl.matchers.GroupMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
public class QuartzSchedulerAdapter {
    @Autowired
    private Scheduler scheduler;

    public void scheduleJob(String jobName, String jobGroup, Class<? extends Job> jobClass,
                            Map<Object, Object> jobDataMap, Date triggerStartTime,
                            boolean deleteIfExists) throws SchedulerException {
        if (deleteIfExists) {
            deleteJobIfExists(jobName, jobGroup);
        }
        JobDetail jobDetail = jobDetail(jobName, jobGroup, jobClass, jobDataMap, false, true);
        Trigger trigger = trigger(jobName, jobGroup, triggerStartTime,
                SimpleScheduleBuilder.simpleSchedule());
        scheduler.scheduleJob(jobDetail, trigger);
    }

    public void scheduleCronJob(String jobName, String jobGroup, Class<? extends Job> jobClass,
                                Map<Object, Object> jobDataMap, String cronExpression,
                                boolean deleteIfExists) throws SchedulerException {
        if (deleteIfExists) {
            deleteJobIfExists(jobName, jobGroup);
        }
        JobDetail jobDetail = jobDetail(jobName, jobGroup, jobClass, jobDataMap, false, true);
        Trigger trigger = cronTrigger(jobName, jobGroup, cronExpression);
        scheduler.scheduleJob(jobDetail, trigger);
    }

    public boolean jobExists(String jobName, String jobGroup) throws SchedulerException {
        return scheduler.getJobDetail(new JobKey(jobName, jobGroup)) != null;
    }

    public boolean deleteJobIfExists(String jobName, String jobGroup) throws SchedulerException {
        if (jobExists(jobName, jobGroup)) {
            return scheduler.deleteJob(JobKey.jobKey(jobName, jobGroup));
        }
        return false;
    }

    public boolean deleteJobs(String jobGroup) throws SchedulerException {
        GroupMatcher<JobKey> jobGroupMatcher = GroupMatcher.jobGroupEquals(jobGroup);
        Set<JobKey> jobKeySet = scheduler.getJobKeys(jobGroupMatcher);
        if (CollectionUtils.isNotEmpty(jobKeySet)) {
            return scheduler.deleteJobs(new ArrayList<>(jobKeySet));
        }
        return false;
    }

    private JobDetail jobDetail(String jobName, String jobGroup,
                                Class<? extends Job> jobClass, Map<Object, Object> jobDataMap,
                                boolean jobDurability, boolean jobShouldRecover) {
        JobBuilder jobBuilder = JobBuilder.newJob(jobClass).withIdentity(jobName, jobGroup)
                .storeDurably(jobDurability).requestRecovery(jobShouldRecover);
        if (MapUtils.isNotEmpty(jobDataMap)) {
            JobDataMap newJobDataMap = new JobDataMap(jobDataMap);
            jobBuilder.usingJobData(newJobDataMap);
        }
        return jobBuilder.build();
    }

    @SuppressWarnings("rawtypes")
    private Trigger trigger(String triggerName, String triggerGroup,
                            Date triggerStartTime, ScheduleBuilder scheduleBuilder) {
        TriggerBuilder triggerBuilder = TriggerBuilder.newTrigger()
                .withIdentity(triggerName, triggerGroup).withSchedule(scheduleBuilder);
        if (triggerStartTime != null) {
            triggerBuilder.startAt(triggerStartTime);
        }
        return triggerBuilder.build();
    }

    private Trigger cronTrigger(String triggerName, String triggerGroup,
                                String cronExpression) {
        return TriggerBuilder.newTrigger()
                .withIdentity(triggerName, triggerGroup)
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();
    }
}
