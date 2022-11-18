package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LabelEntity {
    private int id;
    private String apMac;
    private String battery;
    private String rssi;
    private String imei;
    private LocalDateTime createTime;
    private LocalDateTime reportTime;
    private String screenType;
    private String version;
    private String reportHistory;
}
