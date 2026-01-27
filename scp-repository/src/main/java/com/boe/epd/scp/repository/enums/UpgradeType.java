package com.boe.epd.scp.repository.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum UpgradeType {

    BOTH(true, true),   // 蓝牙 + Wi-Fi
    WIFI_ONLY(false, true),
    BT_ONLY(true, false),
    NONE(false, false);

    private final boolean upgradeBt;
    private final boolean upgradeWifi;

    /** 工厂方法：一句话判定类型 */
    public static UpgradeType of(int btF, int btD, int wifiF, int wifiD) {
        boolean bt   = btF > btD;
        boolean wifi = wifiF > wifiD;
        if (bt && wifi) return BOTH;
        if (wifi)       return WIFI_ONLY;
        if (bt)         return BT_ONLY;
        return NONE;
    }
}
