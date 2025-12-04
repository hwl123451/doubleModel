package com.boe.epd.scp.device.broker.tcp.message.down;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author 10064858
 * @date 2024/11/11 16:13
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ImageDistributionMessage extends DownBaseMessage {
    private String host;
    private String port;
    private String path;
    private String ssl;
    private Integer side;
    private Integer length;
    private Integer wfType;
    private String type;
    private String report_id;
}
