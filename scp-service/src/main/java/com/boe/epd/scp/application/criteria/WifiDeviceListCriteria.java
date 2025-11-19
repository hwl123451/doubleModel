package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class WifiDeviceListCriteria extends PageCriteria {

    @ApiModelProperty(value = "设备名称", required = false, example = "wifi设备")
    private String name;

    @ApiModelProperty(value = "设备id", required = false, example = "05CAF5328")
    private String mac;

    @ApiModelProperty(value = "设备类型 0:9.7寸 1:12.2寸 2: 7.4寸", required = false, example = "0")
    private List<String> epdsize;

    @ApiModelProperty(value = "设备状态 0离线 1在线", required = false, example = "1")
    private Integer devStatus;

    @ApiModelProperty(value = "用户名称", required = false, example = "admin")
    private String userName;

}
