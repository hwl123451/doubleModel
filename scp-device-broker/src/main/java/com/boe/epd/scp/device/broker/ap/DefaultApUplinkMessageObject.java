package com.boe.epd.scp.device.broker.ap;

import lombok.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DefaultApUplinkMessageObject<E> implements ApUplinkMessageObject<E> {
    private Type type;
    private E extend;
    private String apMac;
    private String messageId;
}
