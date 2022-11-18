package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/20 14:21
 */
@Data
@Builder
public class ApPageCriteria extends PageCriteria {

    @ApiModelProperty(value = "设备mac", example = "2c 16 bd 31 00 39")
    private String mac;

    @ApiModelProperty(value = "状态 0-离线 1-在线")
    private Integer status;

    @ApiModelProperty(value = "备注")
    private String tips;

    @ApiModelProperty(value = "用户名称", required = false, example = "admin")
    private String userName;

}
