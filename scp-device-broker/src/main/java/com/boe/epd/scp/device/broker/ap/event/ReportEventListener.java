package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.util.event.EventListener;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface ReportEventListener <EVENT extends ReportEvent> extends EventListener<ReportType, EVENT> {
}
