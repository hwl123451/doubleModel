package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
@Data
public class CardCriteria {

    @ApiModelProperty(value = "蓝牙设备主键(添加不传，更新必传)", required = false, example = "00523fae71f05f113a89e45c0d6b1055")
    private String id;

    @ApiModelProperty(value = "蓝牙设备名称", required = true, example = "桌牌1")
    private String name;

    @ApiModelProperty(value = "蓝牙设备id", required = true, example = "05CAF5328")
    private String mac;

}
