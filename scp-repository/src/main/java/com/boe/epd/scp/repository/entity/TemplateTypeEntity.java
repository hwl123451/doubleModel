package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 10064858
 * @date 2022/11/21 13:25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateTypeEntity {

    /**
     * 主键id
     */
    private Integer id;
    /**
     * 模板类型
     */
    private String screenType;

    /**
     * 尺寸名称
     */
    private String sizeName;

    /**
     * 模板宽度
     */
    private Integer width;

    /**
     * 模板高度
     */
    private Integer height;

    /**
     * 模板颜色名称
     */
    private String colorName;

    /**
     * 模板颜色值
     */
    private String colorValue;

    /**
     *
     */
    private String cardType;
}
