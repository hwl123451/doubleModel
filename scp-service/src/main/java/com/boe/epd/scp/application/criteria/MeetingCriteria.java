package com.boe.epd.scp.application.criteria;

import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/21 16:40
 */
@Data
@Builder
public class MeetingCriteria {
    /**
     * 主键id
     */
    private String id;
    /**
     * 任务名称
     */
    private String name;

    /**
     * 模板id
     */
    private String templateId;

    /**
     * 屏幕类型
     */
    private String screenType;

    /**
     * 预览图地址
     */
    private String previewPath;

    /**
     * 蓝牙设备总数量
     */
    private Integer cards;

    /**
     * 蓝牙设备刷新成功数量
     */
    private Integer okCards;

}
