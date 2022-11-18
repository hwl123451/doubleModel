package com.boe.epd.scp.repository.enums;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
public enum CardResolutionEnum {

    BLUE_74("800x480", "BLE_74"),
    BLUE_122("960x768", "BLE_122");


    CardResolutionEnum(String resolution, String screenType) {
        this.resolution = resolution;
        this.screenType = screenType;
    }

    private String resolution;
    private String screenType;

    public String getResolution() {
        return this.resolution;
    }

    public String getScreenType() {
        return this.screenType;
    }

    public static String getScreenTypeByResolution(String resolution) {
        CardResolutionEnum[] values = CardResolutionEnum.values();
        for (CardResolutionEnum o : values) {
            if (o.getResolution().equals(resolution)) {
                return o.getScreenType();
            }
        }
        return null;
    }

    public static String getResolutionByScreenType(String screenType) {
        for (CardResolutionEnum o : CardResolutionEnum.values()) {
            if (o.getScreenType().equals(screenType)) {
                return o.getResolution();
            }
        }
        return null;
    }

}
