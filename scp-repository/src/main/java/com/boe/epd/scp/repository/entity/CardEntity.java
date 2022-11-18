package com.boe.epd.scp.repository.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardEntity {

    /**
     * 主键id
     */
    private String id;

    /**
     * 设备电量
     */
    private String battery;

    /**
     * 设备的mac地址
     */
    private String mac;

    /**
     * 设备的名称
     */
    private String name;

    /**
     * 设备类型
     */
    private String screenType;

    /**
     * 设备软件版本
     */
    private String version;

    /**
     * 设备在线状态 online-在线 offline-离线
     */
    private String status;

    /**
     * 设备的升级文件类型,广播名的前两个字符
     */
    private String fwType;

    /**
     * 创建人
     */
    private String userId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;

}
