package com.boe.epd.scp.device.broker.ap;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface ApUplinkMessageObject<E> {

    Type getType();

    E getExtend();

    String getMessageId();

    String getApMac();

    enum Type {
        CARD_REPORT, AP_RESPONSE, AP_RESPONSE_RESULT, AP_REPORT, UNKNOWN;
    }
}
