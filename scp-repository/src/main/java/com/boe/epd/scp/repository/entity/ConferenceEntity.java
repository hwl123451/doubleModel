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
public class ConferenceEntity extends BaseEntitiy{

    private Integer id;

    /**参会人数*/
    private Integer participantCount;

    /**会议名称*/
    private String name;

    /**开始时间*/
    private LocalDateTime startTime;

    /**结束时间*/
    private LocalDateTime endTime;

    /**预约人*/
    private String bookerName;

    /**电话号码*/
    private String phone;

    /**会议室id*/
    private Integer roomId;

    /**
     * 会议备注
     */
    private String remark;

}
