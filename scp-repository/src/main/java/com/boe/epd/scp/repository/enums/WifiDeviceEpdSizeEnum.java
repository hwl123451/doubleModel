package com.boe.epd.scp.repository.enums;

import org.springframework.util.StringUtils;

/**
 *
 * @author caoxuhao
 */
public enum WifiDeviceEpdSizeEnum {

    WIFI_9_7(0,"9.7", "960x672", "WIFI_97", 97),
    WIFI_12_2(1,"12.2", "960x768", "WIFI_122", 122),
    WIFI_7_4(2,"7.4", "800x480", "WIFI_74", 74),
    CG_7_4(3,"7.4", "800x480", "CG_74", 74),
    ;

    WifiDeviceEpdSizeEnum(int code, String name, String screenResolutions, String screenType, int picValue) {
        this.code = code;
        this.name = name;
        this.screenResolutions = screenResolutions;
        this.screenType = screenType;
        this.picValue = picValue;
    }

    private int code;//设备上报的属性值
    private String name;//界面显示的屏幕尺寸
    private String screenResolutions;//界面显示的分辨率
    private String screenType;//template表的screenType
    private int picValue;//生成设备下发图片时候用

    public String getName() {
        return name;
    }

    public String getScreenResolutions(){
        return screenResolutions;
    }

    public String getScreenType(){
        return screenType;
    }

    public Integer getCode(){
        return code;
    }

    public static String getNameByCode(Integer code){

        if(code == null)
            return "";

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.code == code){
                return epd.name;
            }
        }

        return "";
    }


    public static String getScreenTypeByCode(Integer code){

        if(code == null)
            return "";

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.code == code){
                return epd.screenType;
            }
        }

        return "";
    }

    public static String getScreenResolutionsByCode(Integer code){

        if(code == null)
            return "";

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.code == code){
                return epd.getScreenResolutions();
            }
        }

        return "";
    }

    public static int getCodeByScreenType(String screenType){

        if(StringUtils.isEmpty(screenType))
            return -1;

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.getScreenType() == screenType){
                return epd.code;
            }
        }

        return -1;
    }

    public static int getPicValueByScreenType(String screenType){

        if(StringUtils.isEmpty(screenType))
            return -1;

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.getScreenType() == screenType){
                return epd.picValue;
            }
        }

        return -1;
    }

    public static int getCodeByScreenResolutions(String screenResolutions){

        if(StringUtils.isEmpty(screenResolutions))
            return -1;

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.screenResolutions.equals(screenResolutions)){
                return epd.code;
            }
        }

        return -1;
    }

    public static int getPicValueByCode(int code){

        if(StringUtils.isEmpty(code))
            return -1;

        for (WifiDeviceEpdSizeEnum epd: WifiDeviceEpdSizeEnum.values()) {
            if(epd.code == code){
                return epd.picValue;
            }
        }

        return -1;
    }
}
