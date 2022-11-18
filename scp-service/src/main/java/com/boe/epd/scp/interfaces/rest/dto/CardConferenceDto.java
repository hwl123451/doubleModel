package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author JessieLzx
 * @since  2022/3/30
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardConferenceDto {

    @ApiModelProperty(value = "主键", example = "00523fae71f05f113a89e45c0d6b1055")
    private String id;

    @ApiModelProperty(value = "设备名称", example = "蓝牙设备1")
    private String name;

    @ApiModelProperty(value = "设备MAC", example = "05CAF5328")
    private String mac;

    @ApiModelProperty(value = "设备在线状态 online-在线 offline-离线", example = "online")
    private String status;

}
