package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WifiDeviceDto {

    @ApiModelProperty(value = "主键", required = false, example = "1")
    private Integer id;

    @ApiModelProperty(value = "设备名称", required = false, example = "wifi设备")
    private String name;

    @ApiModelProperty(value = "设备id", required = false, example = "05CAF5328")
    private String mac;

    @ApiModelProperty(value = "分辨率", required = false, example = "1920x1080")
    private String screenResolutions;

    @ApiModelProperty(value = "信号强度", required = false, example = "-64")
    private String rssi;

    @ApiModelProperty(value = "电量", required = false, example = "100")
    private Integer battery;

    @ApiModelProperty(value = "设备状态", required = false, example = "在线")
    private String devStatus;

    @ApiModelProperty(value = "创建人名称", required = false, example = "张三")
    private String createBy;

    @ApiModelProperty(value = "版本", required = false, example = "1.1.1")
    private String version;

    @ApiModelProperty(value = "设备型号", required = false, example = "1.1.1")
    private String epdSizeName;

    @ApiModelProperty(value = "设备型号", required = false, example = "1.1.1")
    private String epdSize;

    @ApiModelProperty(value = "设备上报信息时间", required = false, example = "2020-01-01 00:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime reportTime;

    @ApiModelProperty(value = "设备升级状态",example = "0-升级中 1-升级完成 2-升级失败")
    private Integer state;

    private Integer offline;

    @ApiModelProperty(value = "设备升级时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime updateTime;
}
