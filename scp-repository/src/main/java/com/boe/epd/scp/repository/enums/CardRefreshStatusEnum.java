package com.boe.epd.scp.repository.enums;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum CardRefreshStatusEnum {
    START("start"), REFRESHING("refreshing"), OK("ok"), NG("ng"), RETRY("retry");

    private String status;

    CardRefreshStatusEnum(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
