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
public class ApReportExtend {
    private String version;
    private String imei;
}
