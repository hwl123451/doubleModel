package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Device;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class DefaultDownlinkMessage<P, T> extends AbstractMessage<P> implements DownlinkMessage<P,T>{

    private T message;

    public DefaultDownlinkMessage(String messageId, Device device, P payload) {
        super(messageId, device, payload);
    }

    @Override
    public void accept(DownlinkMessageEncoder<P, T> encoder) {
        message = encoder.encode(this);
    }

    @Override
    public T get() {
        return message;
    }
}
