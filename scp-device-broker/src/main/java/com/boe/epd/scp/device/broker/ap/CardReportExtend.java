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
public class CardReportExtend {
    private String version;
    private String imei;
    private String apMac;
    private String rssi;
    private String screenType;
    private String battery;
}
