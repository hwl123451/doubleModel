package com.boe.epd.scp.repository.bo.conference;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/1/14 15:31
 */
@Data
public class ConferenceBookingBo {

    /**会议表主键*/
    private Integer conferenceId;

    /**蓝牙模板表id*/
    private String templateId;

    /**会议状态 1正常 2取消*/
    private Integer status;
}
