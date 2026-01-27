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

    CMD_RECEIVE(4,"命令收到"),

    CMD_NOT_RECEIVE(5,"命令未收到"),

    DEVICE_OUTLINE(6,"设备掉线"),

    PICTURE_DOWNLOAD_FAILED(7,"图片下载失败"),
    PICTURE_URL_ERROR(8,"ulr获取失败"),
    DEVICE_BATTERY_LEVEL(9,"电量不足"),
    SCREEN_INIT_FAILED(10,"屏幕初始化失败"),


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

    public String getType() {
        return String.valueOf(code);
    }
}
