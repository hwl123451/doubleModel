package com.boe.epd.scp.repository.enums;

/**
 * wifi刷新状态枚举
 * @author caoxuhao
 */
public enum WifiDeviceFlushStatusEnum {
    WAIT(0,"待刷新"),
    FLUSHING(1,"刷新中"),
    SUCCESS(2,"成功"),
    FAIL(3,"失败"),
    ;

    WifiDeviceFlushStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
