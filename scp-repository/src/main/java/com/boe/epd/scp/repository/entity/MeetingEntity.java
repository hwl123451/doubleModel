package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/21 16:49
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingEntity {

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
     * 创建人
     */
    private String userId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    private String reportId;

}
