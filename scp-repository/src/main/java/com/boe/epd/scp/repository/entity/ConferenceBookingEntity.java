package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/1/14 9:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceBookingEntity {

    private Integer id;

    /**会议表主键*/
    private Integer conferenceId;

    /**蓝牙模板表id*/
    private String templateId;

    /**创建时间*/
    private LocalDateTime createTime;

    /**会议状态 1正常 2取消*/
    private Integer status;

    /**提前刷新时间（单位分钟）*/
    private Integer preFlushTime;


}
