package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author caoxuhao
 */
@Builder
@Data
public class ConferenceListQo {

    /**开始时间*/
    private Date startTime;

    /**结束时间*/
    private Date endTime;

    /**会议室id列表*/
    private List<Integer> roomIds;

}
