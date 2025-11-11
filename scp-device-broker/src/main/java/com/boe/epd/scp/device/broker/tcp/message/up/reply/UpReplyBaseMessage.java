package com.boe.epd.scp.device.broker.tcp.message.up.reply;

import lombok.Data;

/**
 * @author 10064858
 * @date 2024/11/11 16:11
 */

@Data
public class UpReplyBaseMessage {
    private String mac;
    private String cmd;
    private String version;
    private Integer direction;
    private String cmd_id;
}
