package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 *
 */
@Data
public class ConferenceListDto {

    @ApiModelProperty("会议预约主键id")
    private Integer conferenceId;

    @ApiModelProperty("会议名称")
    private String name;

    @ApiModelProperty("会议室id")
    private Integer roomId;

    @ApiModelProperty("开始时间")
    private String time;

    @ApiModelProperty("预约人")
    private String bookerName;

    @ApiModelProperty("电话号码")
    private String phone;

    @ApiModelProperty("会议备注")
    private String remark;

}
