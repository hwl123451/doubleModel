package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.util.event.AbstractEvent;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@SuppressWarnings("rawtypes")
public class RefreshCardResultEvent extends AbstractEvent<RefreshCardResultType> {

    private final ApUplinkMessageObject apUplinkMessageObject;

    public RefreshCardResultEvent(ApUplinkMessageObject apUplinkMessageObject, RefreshCardResultType resultType) {
        super(resultType);
        this.apUplinkMessageObject = apUplinkMessageObject;
    }

    public ApUplinkMessageObject getApUplinkMessageObject() {
        return apUplinkMessageObject;
    }
}
