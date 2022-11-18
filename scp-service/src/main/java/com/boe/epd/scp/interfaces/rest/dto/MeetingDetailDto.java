package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/24 16:38
 */
@ApiModel("MeetingDetail")
@Builder
@Data
public class MeetingDetailDto {

    @ApiModelProperty("任务id")
    private String meetingId;

    @ApiModelProperty("任务名称")
    private String name;

    @ApiModelProperty("屏幕尺寸")
    private String screenType;

    @ApiModelProperty("模板id")
    private String templateId;

    @ApiModelProperty("设备")
    private List<Card> cards;

    @Data
    public static class Card {

        @ApiModelProperty("设备id")
        private String id;

        @ApiModelProperty(value = "设备名称")
        private String name;

        @ApiModelProperty(value = "mac")
        private String mac;

        @ApiModelProperty(value = "设备状态")
        private String status;

        @ApiModelProperty(value = "设备尺寸")
        private String screenType;

        @ApiModelProperty(value = "参数")
        private List<String> params;

    }

}
