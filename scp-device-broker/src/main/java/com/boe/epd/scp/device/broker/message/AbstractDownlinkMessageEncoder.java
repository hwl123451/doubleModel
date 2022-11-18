package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Device;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public abstract class AbstractDownlinkMessageEncoder<P, T> implements DownlinkMessageEncoder<P, T> {

    @Override
    public T encode(DownlinkMessage<P, T> message) {
        Device device = message.getDevice();
        P payload = message.getPayload();
        String messageId = message.getMessageId();
        return doEncode(messageId, device, payload);
    }

    /**
     * implementation of encoding downlink message
     *
     * @param messageId message id
     * @param device    device object
     * @param payload   payload
     * @return result after encoding
     */
    protected abstract T doEncode(String messageId, Device device, P payload);

}
