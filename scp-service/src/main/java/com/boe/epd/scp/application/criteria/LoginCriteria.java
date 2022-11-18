package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录信息bean
 * @author caoxuhao
 */
@ApiModel("登录bean")
@Data
public class LoginCriteria implements Serializable {

    private static final long serialVersionUID = -3993241346100527769L;

    @ApiModelProperty(value = "用户名")
    private String userName;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "图形验证码 自动登录无须传")
    private String code;

}
