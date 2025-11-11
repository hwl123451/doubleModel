package com.boe.epd.scp.device.broker.tcp.message.up;

import lombok.Data;

/**
 * @author 10064858
 * @date 2024/11/12 9:07
 */
@Data
public class UpBaseMessage {
    private String mac;
    private String cmd;
    private String version;
    private Integer direction;
}
