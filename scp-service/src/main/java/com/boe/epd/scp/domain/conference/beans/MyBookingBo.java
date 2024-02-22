package com.boe.epd.scp.domain.conference.beans;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyBookingBo implements ConferenceStatusAble {

    /**
     * 会议表id
     */
    private Integer conferenceId;

    /**
     * 会议名称
     */
    private String name;

    /**
     * 会议状态 未开始，进行中，已结束，取消
     */
    private String status;

    /**
     * 会议室id
     */
    private Integer roomId;

    /**
     * 会议室名称
     */
    private String roomName;

    /**
     * 会议地点
     */
    private String address;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 会议备注
     */
    private String remark;

}
