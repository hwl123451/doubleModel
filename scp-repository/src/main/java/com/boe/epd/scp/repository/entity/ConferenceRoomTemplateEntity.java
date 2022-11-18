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
public class ConferenceRoomTemplateEntity {

    /**
     * 会议室id
     */
    private Integer conferenceRoomId;

    /**
     * 门牌模板id
     */
    private Integer doorplateTemplateId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
