package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 门牌
 * @author: caoxuhao
 * @Date: 2022/1/14 9:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoorplateEntity extends BaseEntitiy{

    private Integer id;

    /**门牌名称*/
    private String name;

    /**设备id*/
    private String mac;

    /** 0:9.7寸 1:12.2寸 2: 7.4寸*/
    private String epdsize;

    /**版本号*/
    private String version;

    /**信号强度 分贝*/
    private String rssi;

    /**电量 0-100*/
    private Integer battery;

    /**环境温度*/
    private Integer temperature;

    /**设备上报信息时间*/
    private LocalDateTime reportTime;

    private String reportId;

}
