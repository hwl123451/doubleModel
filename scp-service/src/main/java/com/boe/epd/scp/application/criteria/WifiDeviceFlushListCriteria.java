package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author caoxuhao
 */
@Data
public class WifiDeviceFlushListCriteria extends PageCriteria {

    @ApiModelProperty(value = "任务名称", required = false, example = "任务1")
    private String name;

}
