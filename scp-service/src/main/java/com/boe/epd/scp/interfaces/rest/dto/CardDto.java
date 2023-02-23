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
 * @since  2022/1/24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {

    @ApiModelProperty(value = "主键", example = "00523fae71f05f113a89e45c0d6b1055")
    private String id;

    @ApiModelProperty(value = "设备名称", example = "蓝牙设备1")
    private String name;

    @ApiModelProperty(value = "AP MAC", example = "00CAF5328")
    private String apMac;

    @ApiModelProperty(value = "信号", example = "-65")
    private String signal;

    @ApiModelProperty(value = "设备MAC", example = "05CAF5328")
    private String mac;

    @ApiModelProperty(value = "设备电量", example = "98")
    private String battery;

    @ApiModelProperty(value = "设备在线状态 online-在线 offline-离线", example = "online")
    private String status;

    @ApiModelProperty(value = "设备类型", example = "BLE_74")
    private String screenType;

    @ApiModelProperty(value = "设备软件版本", example = "1.4.5")
    private String version;

    @ApiModelProperty(value = "设备软件类型", example = "CB")
    private String fwType;

    @ApiModelProperty(value = "创建人名称", required = false, example = "张三")
    private String createBy;

    @ApiModelProperty(value = "上报时间--仅管理员可见")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime reportTime;

}
