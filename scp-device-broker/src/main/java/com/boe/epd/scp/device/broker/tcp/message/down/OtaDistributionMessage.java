package com.boe.epd.scp.device.broker.tcp.message.down;

import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * @author 10064858
 * @date 2024/11/11 16:13
 */
@Data
@SuperBuilder
public class OtaDistributionMessage extends DownBaseMessage {
    private String host;
    private String port;
    private String path;
    private String ssl;
    private Integer currentNum;
    private Integer totalNum;

    private String ota_device_version;
}
