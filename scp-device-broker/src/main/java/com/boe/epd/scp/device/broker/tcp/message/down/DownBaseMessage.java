package com.boe.epd.scp.device.broker.tcp.message.down;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author 10064858
 * @date 2024/11/11 16:11
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DownBaseMessage {
    private String mac;
    private String cmd;
    private String version;
    private Integer direction;
    private String cmd_id;
}
