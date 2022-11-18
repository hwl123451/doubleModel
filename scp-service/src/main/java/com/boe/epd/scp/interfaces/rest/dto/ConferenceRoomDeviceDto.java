package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/17 14:36
 */
@ApiModel("ConferenceRoom")
@Builder
@Data
public class ConferenceRoomDeviceDto {

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("设备名称")
    private String name;

    @ApiModelProperty("设备mac")
    private String mac;

    @ApiModelProperty("设备状态")
    private String status;

    @ApiModelProperty("设备类型 1-wifi 2-蓝牙")
    private Integer type;

    @ApiModelProperty("会议室id")
    private Integer roomId;

}
