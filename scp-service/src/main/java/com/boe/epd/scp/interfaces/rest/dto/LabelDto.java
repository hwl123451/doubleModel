package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author JessieLzx
 * @since  2022/2/10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelDto {

    @ApiModelProperty(value = "主键", example = "1")
    private Integer id;

    @ApiModelProperty(value = "AP MAC", example = "00CAF5328")
    private String apMac;

    @ApiModelProperty(value = "设备电量", example = "98")
    private String battery;

    @ApiModelProperty(value = "设备MAC", example = "05 CA F5 32 8E 4F")
    private String imei;

    @ApiModelProperty(value = "设备类型", example = "BLE_74")
    private String screenType;

    @ApiModelProperty(value = "设备信号强度", example = "-56")
    private String rssi;

    @ApiModelProperty(value = "设备在线状态 online-在线 offline-离线", example = "online")
    private String status;

    @ApiModelProperty(value = "上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime reportTime;

    @ApiModelProperty(value = "设备软件版本", example = "1.4.5")
    private String version;

}
