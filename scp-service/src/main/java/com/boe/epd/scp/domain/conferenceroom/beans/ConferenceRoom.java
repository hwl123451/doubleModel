package com.boe.epd.scp.domain.conferenceroom.beans;

import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/17 15:07
 */
@Builder
@Data
public class ConferenceRoom {

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 会议室名称
     */
    private String roomName;

    /**
     * 会议室类型 1-大型 2-中型 3-小型
     */
    private Integer type;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 会议室位置
     */
    private String address;

    /**
     * 会议室配置
     */
    private String roomConfig;

    /**
     * 会议室负责人
     */
    private String contact;

    /**
     * 联系电话
     */
    private String contactPhone;

}
