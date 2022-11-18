package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/20 14:11
 */
@ApiModel("Ap")
@Builder
@Data
public class ApDto {

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("设备mac")
    private String mac;

    @ApiModelProperty("状态 0-离线 1-在线")
    private Integer status;

    @ApiModelProperty("备注")
    private String tips;

    @ApiModelProperty("版本")
    private String v;

    @ApiModelProperty("上报时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime reportTime;

    @ApiModelProperty("创建人")
    private String userName;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;

}
