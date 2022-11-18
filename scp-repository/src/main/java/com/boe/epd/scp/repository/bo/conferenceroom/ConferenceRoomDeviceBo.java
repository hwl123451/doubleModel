package com.boe.epd.scp.repository.bo.conferenceroom;

import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/2/17 10:11
 */
@Builder
@Data
public class ConferenceRoomDeviceBo {

    /**
     * 主键id
     */
    private String id;

    /**
     * 设备名称
     */
    private String name;

    /**
     * 设备mac
     */
    private String mac;

    /**
     * 设备状态
     */
    private String status;

    /**
     * 设备类型 1-wifi 2-蓝牙
     */
    private Integer type;

    /**
     * 会议室id
     */
    private Integer roomId;
}
