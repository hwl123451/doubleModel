package com.boe.epd.scp.domain.meeting.beans;

import lombok.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MeetingCardSync {
    private String meetingId;
    private String meetingCardId;
    private String cardMac;
    private String backgroundPath;
    private String blocks;
    private String screenType;
    private String side;
    private String stringBlocks;
    private String sendType;
}
