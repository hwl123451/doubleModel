package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WifiDeviceFlushDto {

    @ApiModelProperty(value = "主键", required = false, example = "1")
    private Integer id;

    @ApiModelProperty(value = "任务名称", required = false, example = "任务1")
    private String name;

    @ApiModelProperty(value = "预览图地址", required = false, example = "")
    private String previewPath;

    @ApiModelProperty(value = "设备尺寸", required = false, example = "12.2")
    private String epdSizeName;

    @ApiModelProperty(value = "刷新时间", required = false, example = "2020-01-01 11:33:44")
    private Date flushTime;

    @ApiModelProperty(value = "刷新成功", required = false, example = "1/2")
    private String flushStatus;
}
