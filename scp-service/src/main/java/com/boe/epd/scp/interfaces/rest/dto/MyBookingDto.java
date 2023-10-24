package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyBookingDto {

    @ApiModelProperty("会议id")
    private Integer conferenceId;

    @ApiModelProperty("会议名称")
    private String name;

    @ApiModelProperty("会议状态 未开始，进行中，已结束，取消")
    private String status;

    @ApiModelProperty("会议室名称")
    private String roomName;

    @ApiModelProperty("会议地点")
    private String address;

    @ApiModelProperty("会议时间")
    private String time;

    @ApiModelProperty("会议备注")
    private String remark;
}
