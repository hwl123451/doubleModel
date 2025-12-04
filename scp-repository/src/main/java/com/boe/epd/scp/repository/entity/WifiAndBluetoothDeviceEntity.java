package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WifiAndBluetoothDeviceEntity {
    private Integer id;
    private String mac;
    private String battery;
    private String fwVersion;
    private String fwType;
    private String epdSize;
    private Integer dip;
    private String rssi;
    private Integer keepAlive;
    private String wifiName;
    private String ipAddress;
    private LocalDateTime createTime;
    private LocalDateTime reportTime;
    private Integer offline;

}
