package com.boe.epd.scp.repository.qo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 会议室预约查询
 * @author caoxuhao
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceRoomBookingQo {

    private String address;
    private Integer type;
    private List<String> userIds;

}
