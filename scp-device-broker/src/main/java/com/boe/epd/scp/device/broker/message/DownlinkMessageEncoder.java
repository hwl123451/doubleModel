package com.boe.epd.scp.device.broker.message;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface DownlinkMessageEncoder<P, T> {
    /**
     * encode downlink message
     *
     * @param message downlink message
     * @return result of encoding
     */
    T encode(DownlinkMessage<P, T> message);
}
