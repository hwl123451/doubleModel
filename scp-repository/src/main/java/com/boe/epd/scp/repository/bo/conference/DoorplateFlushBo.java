package com.boe.epd.scp.repository.bo.conference;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/1/17 10:59
 */
@Data
public class DoorplateFlushBo {

    private Integer id;

    /**wifi门牌模板id*/
    private String doorplateTemplateId;

    /**任务名称*/
    private String name;

    /**预览图地址*/
    private String previewPath;

    /** 设备尺寸 0:9.7寸 1:12.2寸 2: 7.4寸*/
    private Integer epdsize;

    /**wifi门牌总数量*/
    private Integer cards;

    /**成功刷新的门牌数*/
    private Integer okCards;

}
