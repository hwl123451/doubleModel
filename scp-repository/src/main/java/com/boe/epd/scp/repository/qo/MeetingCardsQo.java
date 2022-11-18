package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/24 15:03
 */
@Builder
@Data
public class MeetingCardsQo {

    private String meetingId;
    private String serId;
    private String cardMac;

}
