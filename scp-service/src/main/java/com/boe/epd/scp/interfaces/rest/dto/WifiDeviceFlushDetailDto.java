package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WifiDeviceFlushDetailDto {

    @ApiModelProperty("刷新任务id")
    private Integer doorplateFlushId;

    @ApiModelProperty(value = "任务名称")
    private String name;

    @ApiModelProperty(value = "模板id")
    private String templateId;

    @ApiModelProperty(value = "模板尺寸")
    private String screenType;

    @ApiModelProperty(value = "预览图")
    private String previewPath;

    List<WifiDeviceFlushDetailDeviceDto> devices = new ArrayList<>();

}
