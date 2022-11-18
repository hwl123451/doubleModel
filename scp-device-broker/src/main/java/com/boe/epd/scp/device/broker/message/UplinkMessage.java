package com.boe.epd.scp.device.broker.message;

import java.util.function.Supplier;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface UplinkMessage<P, T> extends Message<P>, Supplier<T> {

    /**
     * accept decoder to decode
     *
     * @param decoder uplink message decoder
     */
    void accept(UplinkMessageDecoder<P, T> decoder);
}
