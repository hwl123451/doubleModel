package com.boe.epd.scp.repository.bo.conference;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 查询某段时间内会议
 *
 * @author: caoxuhao
 */
@Data
public class ConferenceListBo {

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
     * 预约人
     */
    private String bookerName;

    /**
     * 电话号码
     */
    private String phone;

    /*
     * 会议备注
     */

    private String remark;
}
