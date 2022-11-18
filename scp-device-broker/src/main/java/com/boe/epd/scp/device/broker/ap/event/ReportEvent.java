package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.util.event.AbstractEvent;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@SuppressWarnings("rawtypes")
public class ReportEvent extends AbstractEvent<ReportType> {
    private final ApUplinkMessageObject apUplinkMessageObject;

    public ReportEvent(ApUplinkMessageObject apUplinkMessageObject, ReportType reportType) {
        super(reportType);
        this.apUplinkMessageObject = apUplinkMessageObject;
    }

    public ApUplinkMessageObject getApUplinkMessageObject() {
        return apUplinkMessageObject;
    }

}
