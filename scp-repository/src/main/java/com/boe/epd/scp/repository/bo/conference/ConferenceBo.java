package com.boe.epd.scp.repository.bo.conference;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/1/14 15:14
 */
@Data
public class ConferenceBo {

    private Integer conferenceId;

    /**
     * 会议名称
     */
    private String name;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 会议室id
     */
    private Integer roomId;

    /**
     * 会议室名称
     */
    private String roomName;

    /**
     * 会议室地址
     */
    private String roomAddress;

    /*
    会议备注
     */
    private String remark;
}
