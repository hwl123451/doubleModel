package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/20 14:21
 */
@Data
@Builder
public class MeetingPageCriteria extends PageCriteria {

    @ApiModelProperty(value = "任务名称" ,example = "蓝牙刷新任务1")
    private String name;

    @ApiModelProperty(value = "状态 0-离线 1-在线")
    private Integer status;

}
