package com.boe.epd.scp.application.criteria;

import lombok.Data;

/**
 * @author chen
 * @version 1.0.0
 * @ProjectName boe-scs
 * @ClassName WifiDoorVO
 * @Description 门牌上报vo
 * @createTime 2020年12月01日 16:11:00
 */
@Data
public class WifiDeviceReportCriteria {
    /**
     * 当前门牌的软件版本号
     */
    private String version;
    /**
     * intent=0表示门牌配置网络成功,服务端需要返回一张网络配置成功的提示图片,
     * intent=1表示获取常规图片
     */
    private Integer intent;

    /**
     * epdsize=0表示门牌尺寸为9.7寸
     * epdsize=1表示门牌尺寸为12.2寸
     * epdsize=2表示门牌尺寸为7.4寸
     */
    private Integer epdsize;
    /**
     * 当前门牌的mac地址
     */
    private String mac;
    /**
     * 当前门牌的wifi信号强度
     */
    private Integer rssi;
    /**
     * 当前门牌的电量百分比
     */
    private Integer battery;
    /**
     * 当前门牌所处的环境温度
     */
    private Integer temperature;

    /**
     * wifi门牌寻图成功图片之后给的反馈请求内容, "download":"ok" 或者 "download": "ng"
     */
    private String download;

    /**
     * wifi门牌寻图之后给的反馈请求的属性:比如"network":"bad"
     */
    private String network;
}
