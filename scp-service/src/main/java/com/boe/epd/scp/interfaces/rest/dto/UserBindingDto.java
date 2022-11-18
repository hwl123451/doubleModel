package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/5 15:38
 */
@Builder
@Data
public class UserBindingDto {
    @ApiModelProperty(value = "主键id")
    private String id;

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "角色id")
    private Integer roleId;

    @ApiModelProperty(value = "是否绑定 0未绑定 1已绑定")
    private Integer binded;
}
