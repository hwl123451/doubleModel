package com.boe.epd.scp.repository.enums;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/13 9:20
 */
public enum UpgradeStatusEnum {
    /**升级中*/
    UPGRADING(0,"UPGRADING"),
    /**升级成功*/
    UPGRADED(1,"UPGRADED"),
    /**升级失败*/
    FAILED(2,"FAILED");

    private Integer code;
    private String msg;

    UpgradeStatusEnum(Integer  code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
