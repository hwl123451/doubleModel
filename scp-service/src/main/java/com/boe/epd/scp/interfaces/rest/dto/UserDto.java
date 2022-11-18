package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/26 11:04
 */
@ApiModel("User")
@Builder
@Data
public class UserDto {

    @ApiModelProperty(value = "主键id")
    private String id;

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "所属角色")
    private String role;

//    @ApiModelProperty(value = "真实姓名")
//    private String realName;
//
//    @ApiModelProperty(value = "手机号")
//    private String phone;

    @ApiModelProperty(value = "角色Id")
    private Integer roleId;

    @ApiModelProperty(value = "角色名")
    private String roleName;

    @ApiModelProperty(value = "备注1")
    private String remark1;

    @ApiModelProperty(value = "备注2")
    private String remark2;
}
