package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Device;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public abstract class AbstractMessage<P> implements Message<P> {
    protected final String messageId;
    protected final Device device;
    protected final P payload;

    public AbstractMessage(String messageId, Device device, P payload) {
        this.messageId = messageId;
        this.device = device;
        this.payload = payload;
    }

    @Override
    public String getMessageId() {
        return messageId;
    }

    @Override
    public Device getDevice() {
        return device;
    }

    @Override
    public P getPayload() {
        return payload;
    }
}
