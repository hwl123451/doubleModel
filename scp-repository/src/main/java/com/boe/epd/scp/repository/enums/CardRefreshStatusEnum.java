package com.boe.epd.scp.repository.enums;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum CardRefreshStatusEnum {
    START("start"),
    REFRESHING("refreshing"),
    OK("ok"),
    NG("ng"),
    RETRY("retry"),

    CMD_RECEIVE("cmd_receive"),

    CMD_NOT_RECEIVE("cmd_not_receive"),

    DEVICE_OUTLINE("device_outline"),

    PICTURE_DOWNLOAD_FAILED("picture_download_failed"),
    PICTURE_URL_ERROR("picture_url_error"),
    DEVICE_BATTERY_LEVEL("device_battery_level"),
    SCREEN_INIT_FAILED("screen_init_failed"),
    HTTP_LENGTH_ERROR("http_length_error")

    ;

    private String status;

    CardRefreshStatusEnum(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
