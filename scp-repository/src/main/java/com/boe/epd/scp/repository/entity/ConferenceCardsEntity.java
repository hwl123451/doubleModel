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
public class ConferenceCardsEntity {

    private Integer id;

    /**会议表主键*/
    private Integer conferenceId;

    /**card表id*/
    private String cardId;

    /**模板参数*/
    private String stringBlocks;

    /**刷新状态 0:A面 1:B 2:AB*/
    private Integer flushStatus;

    /**创建时间*/
    private LocalDateTime createTime;

}
