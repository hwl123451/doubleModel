package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/20 14:21
 */
@Data
@Builder
public class MeetingCardsCriteria {

    @ApiModelProperty(value = "刷新任务id" ,example = "000f5c3b536a9f9c4b714a5ebbfd7be6")
    private String id;

    @ApiModelProperty(value = "设备mac" ,example = "[\"C7 C0 1D F5 E9 10\",\"E0 E7 D7 C5 88 BE\"]")
    private List<String> cardMacs;

    @ApiModelProperty(value = "刷新面 0-A面 1-B面 2-AB面", example = "0")
    private Integer flushType;

    @ApiModelProperty("刷新方式: AP,WIFI")
    private String sendType;

}
