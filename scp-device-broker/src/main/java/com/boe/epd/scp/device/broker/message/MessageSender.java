package com.boe.epd.scp.device.broker.message;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface MessageSender {
    /**
     * send downlink message to device
     *
     * @param message downlink message
     * @param encoder downlink message encoder
     * @param <P>     downlink message payload
     * @param <T>     result of encoding
     */
    <P, T> void send(DownlinkMessage<P, T> message, DownlinkMessageEncoder<P, T> encoder);
}
