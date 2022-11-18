package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Device;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface Message<T> {

    Device getDevice();

    T getPayload();

    String getMessageId();

}
