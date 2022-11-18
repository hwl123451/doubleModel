package com.boe.epd.scp.repository.bo.user;

import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/19 15:45
 */
@Data
public class UserBo {

    /**
     * 主键id
     */
    private String id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 角色id 1超级管理员 2平台管理员 3普通管理员 4普通用户
     */
    private Integer roleId;

    /**
     * 真实姓名
     */
    //private String realName;

    /**
     * 手机号
     */
    //private String phone;

    /**
     * 备注1
     */
    private String remark1;

    /**
     * 备注2
     */
    private String remark2;
}
