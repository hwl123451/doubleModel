package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/24 14:44
 */
@ApiModel("Meeting")
@Builder
@Data
public class MeetingDto {

    @ApiModelProperty(value = "主键id")
    private String id;

    @ApiModelProperty(value = "任务名称")
    private String name;

    @ApiModelProperty(value = "预览图地址")
    private String previewPath;

    @ApiModelProperty(value = "屏幕类型")
    private String screenType;

    @ApiModelProperty(value = "刷新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime flushTime;

    @ApiModelProperty(value = "刷新成功", example = "1/2")
    private String flushStatus;

}
