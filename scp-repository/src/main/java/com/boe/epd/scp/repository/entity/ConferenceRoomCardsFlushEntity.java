package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/18 10:07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceRoomCardsFlushEntity {

    private Integer id;

    /**
     * 会议室id
     */
    private Integer conferenceRoomId;

    private Integer conferenceId;

    /**
     * 蓝牙门牌mac
     */
    private String cardMac;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 刷新结果 空:未刷新 ok-{side}:成功,side:刷新面 retry:重试 ng:失败
     */
    private String status;
    /**
     * 序列号
     */
    private String serId;
    /**
     * 刷新更新时间
     */
    private LocalDateTime updateTime;
}
