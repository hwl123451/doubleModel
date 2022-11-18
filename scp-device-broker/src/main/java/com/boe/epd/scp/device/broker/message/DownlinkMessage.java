package com.boe.epd.scp.device.broker.message;

import java.util.function.Supplier;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface DownlinkMessage<P, T> extends Message<P>, Supplier<T> {
    /**
     * accept encoder to encode
     *
     * @param encoder downlink message encoder
     */
    void accept(DownlinkMessageEncoder<P, T> encoder);
}
