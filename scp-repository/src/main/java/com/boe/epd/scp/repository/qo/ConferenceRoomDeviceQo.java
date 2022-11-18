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
public class ConferenceRoomDeviceQo {

    private String name;
    private Integer epdsize;
    private String screenType;
    private String userId;
    private Integer roomId;

}
