package com.boe.epd.scp.domain.conference.beans;

import java.time.LocalDateTime;

/**
 * 能计算会议状态的实体类
 * @author: caoxuhao
 * @Date: 2022/1/14 15:58
 */
public interface ConferenceStatusAble {

    Integer getConferenceId();

    void setConferenceId(Integer conferenceId);

    String getStatus();

    void setStatus(String status);

    LocalDateTime getStartTime();

    void setStartTime(LocalDateTime startTime);

    LocalDateTime getEndTime();

    void setEndTime(LocalDateTime endTime);
}
