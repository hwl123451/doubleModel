package com.boe.epd.scp.repository.enums;

/**
 *
 * @author caoxuhao
 */
public enum WifiDeviceStatusEnum {
    OFF_LINE(0,"离线"),
    ON_LINE(1,"在线") ;

    WifiDeviceStatusEnum(int code, String name) {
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
