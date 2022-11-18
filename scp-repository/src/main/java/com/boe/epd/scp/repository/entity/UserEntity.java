package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/26 11:10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    /**
     * 主键id
     */
    private String id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 角色
     */
    private String role;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 真实姓名
     */
    //private String realName;

    /**
     * 手机号
     */
    //private String phone;

    /**
     * 角色id 1超级管理员 2平台管理员 3普通管理员 4普通用户
     */
    private Integer roleId;

    /**
     * 创建人id
     */
    private String userId;

    /**
     * 创建人姓名
     */
    private String createBy;
    /**
     * 备注1
     */
    private String remark1;
    /**
     * 备注2
     */
    private String remark2;

}
