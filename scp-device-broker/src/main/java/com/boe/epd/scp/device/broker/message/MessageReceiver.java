package com.boe.epd.scp.device.broker.message;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface MessageReceiver {
    /**
     * receive uplink message of device
     *
     * @param message uplink message
     * @param decoder uplink message decoder
     * @param <P>     uplink message payload
     * @param <T>     result of decoding
     */
    <P, T> void receive(UplinkMessage<P, T> message, UplinkMessageDecoder<P, T> decoder);
}
