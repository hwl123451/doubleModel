package com.boe.epd.scp.repository.bo.conference;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/1/17 10:59
 */
@Data
public class DoorplateBo {

    private Integer id;

    /**门牌名称*/
    private String name;

    /**设备id*/
    private String mac;

    /** 0:9.7寸 1:12.2寸 2: 7.4寸*/
    private String epdsize;

    /**信号强度 分贝*/
    private String rssi;

    /**电量 0-100*/
    private Integer battery;

    /**设备上报信息时间*/
    private LocalDateTime reportTime;

    /**创建人名称*/
    private String createBy;

    /**版本*/
    private String version;

    /**
     * 设备升级状态 0-升级中 1-升级成功 2-升级失败
     */
    private Integer state;

    /**
     * 双模设备在线强约束条件 0-在线 1-离线
     */
    private Integer offline;

    /**
     * 升级时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime updateTime;
}
