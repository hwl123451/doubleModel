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
public class ConferenceRoomCardsEntity {

    /**
     * 会议室id
     */
    private Integer conferenceRoomId;

    /**
     * 蓝牙门牌id
     */
    private String cardId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
