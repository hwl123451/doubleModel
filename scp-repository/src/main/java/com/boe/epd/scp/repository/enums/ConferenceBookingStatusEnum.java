package com.boe.epd.scp.repository.enums;

/**
 * @author: caoxuhao
 * @Date: 2022/1/14 15:41
 */
public enum ConferenceBookingStatusEnum {

    NORMAL(1, "正常"),
    CANCEL(2, "取消");

    private int code;
    private String message;

    ConferenceBookingStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static String getMessage(int code) {
        for (ConferenceBookingStatusEnum status : ConferenceBookingStatusEnum.values()) {
            if (status.getCode() == code) {
                return status.getMessage();
            }
        }
        return "";
    }

    public int getCode(){
        return this.code;
    }

    public String getMessage(){
        return this.message;
    }
}
