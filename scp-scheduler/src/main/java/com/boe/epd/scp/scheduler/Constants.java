package com.boe.epd.scp.scheduler;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class Constants {
    public static final long DEFAULT_CARDS_REFRESHING_INTERVAL_MILLIS_BEFORE_CONFERENCE = 10 * 60 * 1000;
    public static final long MIN_CARDS_REFRESHING_INTERVAL = 0L;
    public static final String CONFERENCE_JOB_GROUP_PREFIX = "conference-";
    public static final String REFRESH_CARDS_PICTURE_JOB = "refresh_cards_picture";
    public static final long DEFAULT_DOORPLATES_REFRESHING_INTERVAL_MILLIS_BEFORE_CONFERENCE_START = 10 * 60 * 1000L;
    public static final long DEFAULT_DOORPLATES_REFRESHING_INTERVAL_MILLIS_BEFORE_CONFERENCE_END = 60 * 1000L;
    public static final long MIN_DOORPLATES_REFRESHING_INTERVAL = 0L;
    public static final long MIN_CONFERENCE_PERIOD = 29 * 60 * 1000L;//因为存在23:59:59秒，所以校验改成29分钟
    public static final String CONFERENCEROOM_JOB_GROUP_PREFIX = "conferenceroom-";
    public static final String REFRESH_DOORPLATES_PICTURE_JOB1_PREFIX = "refresh_doorplate_picture1-";
    public static final String REFRESH_DOORPLATES_PICTURE_JOB2_PREFIX = "refresh_doorplate_picture2-";
    public static final String REFRESH_DOORPLATES_PICTURE_JOB0_PREFIX = "refresh_doorplate_picture0";
    public static final Integer REFRESH_DOORPLATES_JOBS_PER_GROUP = 50;
    public static final String DAILY_REFRESH_DOORPLATES_PICTURE_JOB = "daily_refresh_doorplate_picture";
    public static final String DAILY_JOB_GROUP = "daily_job_group";
    public static final String CARDS_STATUS_CHECK_JOB = "cards_status_check";
    public static final String CARDS_JOB_GROUP = "cards_job_group";
    public static final String CARDS_RFRESH_TIMEOUT_CHECK_JOB = "cards_refresh_timeout_check";
    public static final String REFRESH_JOB_GROUP = "refresh_job_group";
}
