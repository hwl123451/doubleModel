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
public class ConferenceRoomDevicePageCriteria extends PageCriteria {

    @ApiModelProperty(value = "设备名称", example = "门牌")
    private String name;

    @ApiModelProperty(value = "设备类型 0:9.7寸 1:12.2寸 2: 7.4寸", example = "0")
    private Integer epdsize;

    @ApiModelProperty(value = "会议室id", example = "1")
    private Integer roomId;

}
