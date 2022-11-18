package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/17 14:05
 */
@Builder
@Data
public class ConferenceRoomQo {

    private String roomName;
    private Integer type;
    private List<String> userIds;
    private String mac;

}
