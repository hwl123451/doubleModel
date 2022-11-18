package com.boe.epd.scp.repository.bo.dooplatetemplate;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

/**
 * @author JessieLzx
 * @since  2022/2/25
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoorplateTemplateBo {

    /**
     * 主键id
     */
    private Integer id;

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
     * 模板底图是否共享 0-否 1-是
     */
    private Integer isShared;

    /**
     * 创建人
     */
    private String userId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;
    /**
     * 是否默认模板
     */
    private Boolean common;

}
