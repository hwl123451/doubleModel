package com.boe.epd.scp.scheduler;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface ConferenceCardScheduler {

    /**
     * schedule job for refreshing cards before conference start
     *
     * @param conferenceId                             conference id
     * @param conferenceStartTimestamp                 conference start timestamp
     * @param refreshingIntervalMillisBeforeConference refreshing interval before conference start
     * @throws ScheduleException exception thrown by scheduler
     */
    void refreshCardsPicture(Integer conferenceId, Long conferenceStartTimestamp,
                             Long refreshingIntervalMillisBeforeConference) throws ScheduleException;

    /**
     * unschedule job for refreshing cards before conference start
     *
     * @param conferenceId conference id
     * @throws ScheduleException exception thrown by scheduler
     */
    void cancelConference(Integer conferenceId) throws ScheduleException;
}
