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
public class ConferenceCardsFlushEntity {

    private Integer id;

    /**
     * 会议表主键
     */
    private Integer conferenceId;

    /**
     * card表mac
     */
    private String cardMac;

    /**
     * 刷新结果 空:未刷新 ok-{side}:成功,side:刷新面 retry:重试 ng:失败
     */
    private String status;
    /**
     * 序列号
     */
    private String serId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 刷新更新时间
     */
    private LocalDateTime updateTime;
}
