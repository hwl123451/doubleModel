package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class WifiDeviceFlushTemplateCriteria {

    @ApiModelProperty(value = "wifi设备id", required = true, example = "1")
    private Integer id;

    @ApiModelProperty(value = "wifi模板参数", required = false, example = "")
    private List<String> params;
}
