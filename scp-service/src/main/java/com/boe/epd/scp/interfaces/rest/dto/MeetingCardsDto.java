package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/24 16:38
 */
@ApiModel("MeetingCards")
@Builder
@Data
public class MeetingCardsDto {

    @ApiModelProperty(value = "主键id")
    private String id;

    @ApiModelProperty(value = "蓝牙设备刷新id")
    private String meetingId;

    @ApiModelProperty(value = "设备名称")
    private String cardName;

    @ApiModelProperty(value = "设备MAC")
    private String cardMac;

    @ApiModelProperty(value = "刷新状态 0-待刷新 1-刷新中 2-成功 3-失败")
    private String status;

    @ApiModelProperty(value = "刷新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime flushTime;

}
