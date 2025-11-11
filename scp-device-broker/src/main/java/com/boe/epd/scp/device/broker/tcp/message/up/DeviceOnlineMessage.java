package com.boe.epd.scp.device.broker.tcp.message.up;

import lombok.Data;

/**
 * @author 10064858
 * @date 2024/11/12 9:09
 */
@Data
public class DeviceOnlineMessage extends UpBaseMessage {
    private String epdsize;
    private Integer battery;
    private Integer temperature;
    private Integer rssi;
    private String fw_version;
    private String fw_type;
    private String wifi_name;
    private Integer dip;
    private Integer keep_alive;

    private String result;

    private String cmd_id;
}
