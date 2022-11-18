package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/16 16:12
 */
@Data
public class UpgradeValidCriteria {
    @ApiModelProperty(value = "id")
    private Integer id;
    @ApiModelProperty(value = "是否可用 0-不可用 1-可用")
    private Integer valid;
}
