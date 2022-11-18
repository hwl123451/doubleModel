package com.boe.epd.scp.repository.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author panhong
 * @date 2022/2/15 17:05
 */
@Getter
@AllArgsConstructor
public enum DeviceTypeEnum {

    WIFI(1, "wifi设备"),
    CARD(2, "蓝牙设备");

    private Integer type;
    private String desc;

}
