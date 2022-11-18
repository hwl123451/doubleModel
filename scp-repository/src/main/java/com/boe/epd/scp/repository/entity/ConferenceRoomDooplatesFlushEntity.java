package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/10 18:41
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceRoomDooplatesFlushEntity {
    private Integer id;

    /**
     * 会议室id
     */
    private Integer conferenceRoomId;
    /**
     * 会议id
     */
    private Integer conferenceId;

    /**
     * wifi门牌mac
     */
    private String doorplateMac;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /** 刷新状态 1 ok 2 ng*/
    private String status;
}
