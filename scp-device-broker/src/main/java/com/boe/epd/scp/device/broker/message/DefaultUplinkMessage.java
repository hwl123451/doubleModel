package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Device;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class DefaultUplinkMessage<P, T> extends AbstractMessage<P> implements UplinkMessage<P, T> {

    private T messageObject;

    public DefaultUplinkMessage(String messageId, Device device, P payload) {
        super(messageId, device, payload);
    }

    @Override
    public void accept(UplinkMessageDecoder<P, T> decoder) {
        messageObject = decoder.decode(this);
    }

    @Override
    public T get() {
        return messageObject;
    }
}
