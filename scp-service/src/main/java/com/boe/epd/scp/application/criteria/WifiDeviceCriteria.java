package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author caoxuhao
 */
@Data
public class WifiDeviceCriteria {

    @ApiModelProperty(value = "wifi设备主键(添加不传，更新必传)", required = false, example = "1")
    private Integer id;

    @ApiModelProperty(value = "设备名称", required = true, example = "3-5会议室wifi门牌")
    private String name;

    @ApiModelProperty(value = "设备id", required = true, example = "05CAF5328")
    private String mac;

}
