package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author panhong
 * @date 2022/1/19 15:36
 */
@Data
@Builder
public class ApCriteria {

    @ApiModelProperty(value = "主键id")
    @NotBlank(message = "设备id不能为空")
    private String mac;

    @ApiModelProperty(value = "备注")
    private String tips;

}
