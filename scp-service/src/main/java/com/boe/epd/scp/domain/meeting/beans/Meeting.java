package com.boe.epd.scp.domain.meeting.beans;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/24 15:16
 */
@Builder
@Data
public class Meeting {

    /**
     * 主键id
     */
    private String id;

    /**
     * 任务名称
     */
    private String name;

    /**
     * 屏幕类型
     */
    private String screenType;

    /**
     * 预览图地址
     */
    private String previewPath;

    /**
     * 刷新时间
     */
    private LocalDateTime flushTime;

    /**
     * 蓝牙设备总数量
     */
    private Integer cards;

    /**
     * 成功刷新的蓝牙设备数量
     */
    private Integer okCards;

    /**
     * 刷新成功（1/2）
     */
    private String flushStatus;

    /**
     * 模板id
     */
    private String templateId;

}
