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
public class MeetingTemplate {

    /**
     * 刷新任务主键id
     */
    private String id;

    private String cardMac;

    private String meetingCardId;

    private String stringBlocks;

    private String blocks;

    private Integer screenSize;

    private String bgImgName;

    private String userId;

}
