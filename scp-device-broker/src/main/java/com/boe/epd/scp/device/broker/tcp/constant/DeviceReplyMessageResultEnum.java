package com.boe.epd.scp.device.broker.tcp.constant;

import lombok.Getter;


public enum DeviceReplyMessageResultEnum {
    PICTURE_UPDATE_OK(1, "1", "PictureUpdateOK"),
    PICTURE_BIN_ERROR(2, "2", "PictureUpdateNG"),
    PICTURE_HTTP_TIME_OUT(3, "3", "PictureUpdateTimeOut"),
    PICTURE_POWER_LOW(4, "4", "DevicePowerLowLimit"),
    SD_STORE_ERROR(5, "5", "SDCardOFF"),
    DEVICE_OUTLINE(6,"6","DEVICE_DOWNLOAD_OUTLINE"),

    SCREEN_INIT_FAILED(7,"7","SCREEN_INIT_FAILED"),

    HTTP_DOWNLOAD_SIZE_ERROR(8,"8","httpDownloadSizeError"),

    PICTURE_SEND_BLUE_CHIP_FAILED(10,"10","PICTURE_SEND_BLUE_CHIP_FAILED"),

    PICTURE_UPDATE_NG_END(12,"12","PictureUpdateNG"),
    PICTURE_UPDATE_TIMEOUT_END(13,"13","PictureUpdateTimeOut"),

    DEVICE_OUTLINE_END(16,"16","DeviceDownloadOutLine"),
    HTTP_DOWNLOAD_SIZE_ERROR_END(18,"18","httpDownloadSizeError");

    @Getter
    private final int code;
    @Getter
    private final String codeName;
    @Getter
    private final String message;

    DeviceReplyMessageResultEnum(Integer code, String codeName, String additionMessage) {
        this.code = code;
        this.codeName = codeName;
        this.message = additionMessage;
    }

    public Integer getCodeFromCodes(String codeName) {
        for (DeviceReplyMessageResultEnum a : DeviceReplyMessageResultEnum.values()) {
            if (a.getCodeName().equals(codeName)) {
                return a.getCode();
            } else {
                break;
            }
        }
        return null;
    }

    public String getMessageFromCodes(String codeName) {
        for (DeviceReplyMessageResultEnum a : DeviceReplyMessageResultEnum.values()) {
            if (a.getCodeName().equals(codeName)) {
                return a.getMessage();
            } else {
                break;
            }
        }
        return null;
    }

    public String getMessageFromCodes(Integer code) {
        for (DeviceReplyMessageResultEnum a : DeviceReplyMessageResultEnum.values()) {
            if (a.getCode() == code) {
                return a.getMessage();
            } else {
                break;
            }
        }
        return null;
    }
}