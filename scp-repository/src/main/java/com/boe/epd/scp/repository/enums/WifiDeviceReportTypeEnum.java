package com.boe.epd.scp.repository.enums;

/**
 * @author chen
 * @version 1.0.0
 * @ProjectName boe-scs
 * @ClassName WifiDeviceReportTypeEnum
 * @createTime 2020年12月01日 16:28:00
 */
public enum WifiDeviceReportTypeEnum {

    /**
     * 配网成功
     */
    NETWORK_SUCCESS(0, "network_success"),
    /**
     * 例行寻图
     */
    SEARCH_IMAGE(1, "search_image"),
    RESPONSE_OK(2, "ok"),
    RESPONSE_NG(3, "ng"),
    RESPONSE_UNKONWN(4, "");
    private final int code;
    private final String name;

    WifiDeviceReportTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static WifiDeviceReportTypeEnum getInstance(int code) {
        for (WifiDeviceReportTypeEnum type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        return null;
    }

    public static WifiDeviceReportTypeEnum getInstance(String name) {
        for (WifiDeviceReportTypeEnum type : values()) {
            if (type.name.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
