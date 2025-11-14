package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CardsSyncDto {
    @JsonProperty("meeting_cards_content")
    @ApiModelProperty("刷新内容集合")
    private List<Content> contents;

    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class Content {
        @ApiModelProperty("刷新任务id")
        private String meetingCardId;
        @ApiModelProperty("设备mac, 格式: xx xx xx xx xx xx")
        private String cardMac;
        @ApiModelProperty("模板的背景图")
        private String backgroundPath;
        @ApiModelProperty("模板块信息")
        private String blocks;
        @ApiModelProperty("设备类型")
        private String screenType;
        @ApiModelProperty("刷新面: A, B, AB")
        private String side;
        @ApiModelProperty("刷新方式: AP,WIFI")
        private String sendType;
    }
}
