package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/24 9:25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingCardsEntity {

    /**
     * 主键id
     */
    private String id;

    /**
     * 蓝牙设备刷新id
     */
    private String meetingId;

    /**
     * 蓝牙设备id
     */
    private String cardId;

    /**
     * 蓝牙设备Mac
     */
    private String cardMac;

    /**
     * 蓝牙设备名称
     */
    private String cardName;

    /**
     * 模板参数
     */
    private String stringBlocks;

    private String serId;

    /**
     * 刷新状态
     */
    private String status;

    /**
     * 创建人
     */
    private String userId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 刷新时间
     */
    private LocalDateTime updateTime;

}
