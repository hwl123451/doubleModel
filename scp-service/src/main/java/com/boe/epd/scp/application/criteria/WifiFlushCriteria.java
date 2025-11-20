package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class WifiFlushCriteria {

    @ApiModelProperty(value = "wifi刷新表主键", required = true, example = "1")
    private Integer id;

    @ApiModelProperty(value = "wifi设备id列表", required = true, example = "")
    private List<Integer> wifiIds;


    @ApiModelProperty("刷新面: 0 A, 1 B, 2 AB")
    private Integer side;

}
