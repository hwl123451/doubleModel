package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/24 15:03
 */
@Builder
@Data
public class MeetingTemplateQo {

    private String meetingId;
    private List<String> cardMacs;

}
