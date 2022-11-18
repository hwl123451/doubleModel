package com.boe.epd.scp.repository.enums;

/**
 * @author: caoxuhao
 * @Date: 2021/2/23 10:36
 */
public class SysRoleEnum {
    /**超级管理员*/
    public static final int ROOT = 1;

    /**平台管理员*/
    public static final int PLATFORM_ADMIN = 2;

    /**普通管理员*/
    public static final int NORMAL_ADMIN = 3;

    /**普通用户*/
    public static final int NORMAL_USER = 4;

    public static String getRoleName(Integer roleId){

        if(roleId == null) {
            return null;
        }

        switch (roleId){
            case ROOT:
                return "超级管理员";
            case PLATFORM_ADMIN:
                return "平台管理员";
            case NORMAL_ADMIN:
                return "普通管理员";
            case NORMAL_USER:
                return "普通用户";
            default:
                return null;
        }
    }

}
