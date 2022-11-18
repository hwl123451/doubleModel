package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Getter
@Setter
public class ImageDto {
    @ApiModelProperty("用户ID")
    private String userId;
    @ApiModelProperty("模板块")
    private List<Map<String, Object>> blocks;
    @ApiModelProperty("模板块文本填充内容，格式：[\"\",\"text1\",\"text2\"]")
    private List<String> stringBlocks;
    @ApiModelProperty("屏幕尺寸")
    private Integer screenSize;
    @ApiModelProperty("设备ID")
    private Integer deviceId;
    @ApiModelProperty("会议室ID，会议室门牌可用")
    private Integer conferenceRoomId;
    @ApiModelProperty("背景图文件名")
    private String backgoundImageName;
    @ApiModelProperty("EPD类型，1：蓝牙，2：WIFI")
    private Integer category;
}
