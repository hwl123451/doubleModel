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
public class UpgradeApBlePayload {
    private String firmwareUrl;
}
