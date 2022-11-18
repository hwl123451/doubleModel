package com.boe.epd.scp.repository.bo.card;

import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/24 15:16
 */
@Data
public class CardBo {

    /**
     * 蓝牙设备id
     */
    private String id;

    /**
     * 设备名称
     */
    private String name;

    /**
     * mac
     */
    private String mac;

    /**
     * 设备状态
     */
    private String status;

    /**
     * 设备尺寸
     */
    private String screenType;

    /**
     * 参数
     */
    private String stringBlocks;

}
