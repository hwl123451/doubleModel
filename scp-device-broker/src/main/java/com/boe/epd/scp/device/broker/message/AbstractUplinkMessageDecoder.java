package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Device;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public abstract class AbstractUplinkMessageDecoder<P, T> implements UplinkMessageDecoder<P, T> {

    @Override
    public T decode(UplinkMessage<P, T> message) {
        Device device = message.getDevice();
        P payload = message.getPayload();
        String messageId = message.getMessageId();
        return doDecode(messageId, device, payload);
    }

    /**
     * implementation of decoding uplink message
     *
     * @param messageId message id
     * @param device    device object
     * @param payload   payload
     * @return result after decoding
     */
    protected abstract T doDecode(String messageId, Device device, P payload);

}
