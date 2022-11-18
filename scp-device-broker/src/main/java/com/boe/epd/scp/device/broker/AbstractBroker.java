package com.boe.epd.scp.device.broker;

import com.boe.epd.scp.device.broker.message.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public abstract class AbstractBroker implements MessageSender, MessageReceiver {

    @Override
    public <P, T> void send(DownlinkMessage<P, T> message, DownlinkMessageEncoder<P, T> encoder) {
        message.accept(encoder);
        doSend(message);
    }

    @Override
    public <P, T> void receive(UplinkMessage<P, T> message, UplinkMessageDecoder<P, T> decoder) {
        message.accept(decoder);
        doReceive(message);
    }

    /**
     * implementation of sending downlink message
     *
     * @param message downlink message
     */
    protected abstract void doSend(@SuppressWarnings("rawtypes") DownlinkMessage message);

    /**
     * implementation of receiving uplink message
     *
     * @param message uplink message
     */
    protected abstract void doReceive(@SuppressWarnings("rawtypes") UplinkMessage message);

}
