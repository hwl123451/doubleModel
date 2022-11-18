package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class WifiDeviceFlushCriteria {

    @ApiModelProperty(value = "wifi刷新表主键(添加不传，更新必传)", required = false, example = "1")
    private Integer id;

    @ApiModelProperty(value = "wifi模板id", required = true, example = "1")
    private String templateId;

    @ApiModelProperty(value = "任务名称", required = true, example = "名称")
    private String name;

    @ApiModelProperty(value = "wifi设备列表", required = true, example = "")
    private List<WifiDeviceFlushTemplateCriteria> wifis = new ArrayList<>();

}
