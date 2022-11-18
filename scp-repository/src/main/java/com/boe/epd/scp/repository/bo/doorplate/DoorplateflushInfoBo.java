package com.boe.epd.scp.repository.bo.doorplate;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/2/21 11:06
 */
@Data
public class DoorplateflushInfoBo {

    /**wifi门牌刷新表id*/
    private Integer doorplateFlushId;

    /**wifi门牌表id*/
    private Integer doorplateId;

    /**刷新时间*/
    private LocalDateTime flushTime;

    /** 刷新状态 0刷新中 1成功 2失败*/
    private Integer status;

    private String mac;

    /**设备名称*/
    private String name;
}
