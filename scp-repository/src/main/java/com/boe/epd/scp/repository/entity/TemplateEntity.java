package com.boe.epd.scp.repository.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateEntity {

    /**
     * 主键id
     */
    private String id;

    /**
     * 模板对应的样式
     */
    private String blocks;

    /**
     * 模板名称
     */
    private String name;

    /**
     * 模板类型
     */
    private String screenType;

    /**
     * 模板高度
     */
    private Integer height;

    /**
     * 模板宽度
     */
    private Integer width;

    /**
     * 上传背景图时返回的文件名
     */
    private String path;

    /**
     * 是否公共
     */
    private Boolean common;

    /**
     * 创建人
     */
    private String userId;

    /**
     * 模板支持的颜色
     */
    private String colorName;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;

}
