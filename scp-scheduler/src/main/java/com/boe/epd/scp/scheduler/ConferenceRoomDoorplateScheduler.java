package com.boe.epd.scp.scheduler;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface ConferenceRoomDoorplateScheduler {

    /**
     * schedule job for refreshing doorplates before conference start and end
     *
     * @param conferenceId                                  conference id
     * @param conferenceRoomId                              conference room id
     * @param conferenceStartTimestamp                      conference start timestamp
     * @param conferenceEndTimestamp                        conference end timestamp
     * @param refreshingIntervalMillisBeforeConferenceStart refreshing interval before conference start
     * @param refreshingIntervalMillisBeforeConferenceEnd   refreshing interval before conference end
     * @throws ScheduleException exception thrown by scheduler
     */
    void refreshDoorplatePicture(Integer conferenceId, Integer conferenceRoomId,
                                 Long conferenceStartTimestamp,
                                 Long conferenceEndTimestamp,
                                 Long refreshingIntervalMillisBeforeConferenceStart,
                                 Long refreshingIntervalMillisBeforeConferenceEnd) throws ScheduleException;

    /**
     * refreshing doorplates right now
     *
     * @param conferenceRoomId conference room id
     * @throws ScheduleException exception thrown by scheduler
     */
    void refreshDoorplatePictureNow(Integer conferenceRoomId) throws ScheduleException;

    /**
     * because of removing conference room,
     * unschedule for refreshing doorplates before conference start and end
     *
     * @param conferenceRoomId conference room id
     * @throws ScheduleException exception thrown by scheduler
     */
    void removeConferenceRoom(Integer conferenceRoomId) throws ScheduleException;

    /**
     * because of canceling conference,
     * unschedule for refreshing doorplates before conference start and end
     *
     * @param conferenceRoomId conference room id
     * @param conferenceId     conference id
     * @throws ScheduleException exception thrown by scheduler
     */
    void cancelConference(Integer conferenceRoomId, Integer conferenceId) throws ScheduleException;
}
