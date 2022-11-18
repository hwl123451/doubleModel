package com.boe.epd.scp.domain.meeting.beans;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/24 15:16
 */
@Builder
@Data
public class MeetingCards {

    /**
     * 主键id
     */
    private String id;

    /**
     * 蓝牙设备刷新id
     */
    private String meetingId;

    /**
     * 蓝牙设备id
     */
    private String cardId;

    /**
     * 蓝牙设备Mac
     */
    private String cardMac;

    /**
     * 蓝牙设备名称
     */
    private String cardName;

    /**
     * 刷新状态
     */
    private String status;

    /**
     * 刷新时间
     */
    private LocalDateTime flushTime;

}
