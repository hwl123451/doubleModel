package com.boe.epd.scp.device.broker.tcp.comconfig;

public enum CmdMessageEnum {
    IMAGE_DISTRIBUTION_SEND("IMAGE_DISTRIBUTION", 1),

    HEART_BEAT_REPLY("HEART_BEAT", 1),

    OTA_DISTRIBUTION_SEND("OTA_DISTRIBUTION", 1),

    SET_HEART_TIME_SEND("SET_HEART_TIME", 1),

    DETECTION_STATE_SEND("DETECTION_STATE", 1),

    IMAGE_CAROUSEL_SEND("IMAGE_CAROUSEL", 1),


    DEVICE_POWER_OFF_SEND("DEVICE_POWER_OFF", 1),

    DEVICE_POWER_OFF_ONLINE_SEND("DEVICE_TIME_LAPSE_POWER_OFF",1);
    private final String cmd;
    private final Integer direction;

    CmdMessageEnum(String cmd, Integer direction) {
        this.cmd = cmd;
        this.direction = direction;
    }

    public String getCMD() {
        return cmd;
    }

    public Integer getDirection() {
        return direction;
    }
}
