package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/17 15:56
 */
@Data
@Builder
public class ConferenceRoomPageCriteria extends PageCriteria {

    @ApiModelProperty(value = "会议室名称", example = "测试会议室")
    private String roomName;

    @ApiModelProperty(value = "会议室类型 1-大型 2-中型 3-小型", example = "1")
    private Integer type;

    @ApiModelProperty(value = "设备mac", example = "C7 C0 1D F5 E9 10")
    private String mac;

}
