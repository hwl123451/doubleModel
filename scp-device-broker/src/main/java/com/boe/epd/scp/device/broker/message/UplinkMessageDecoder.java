package com.boe.epd.scp.device.broker.message;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface UplinkMessageDecoder<P, T> {
    /**
     * decode downlink message
     *
     * @param message uplinkd message
     * @return result of decoding
     */
    T decode(UplinkMessage<P, T> message);
}
