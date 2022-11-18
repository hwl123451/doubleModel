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
public class ConferenceRoomDoorplatesEntity {

    /**
     * 会议室id
     */
    private Integer conferenceRoomId;

    /**
     * wifi门牌id
     */
    private Integer doorplateId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
