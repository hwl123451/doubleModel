package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@ApiModel("TemplateDto")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDto {

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("模板名称")
    private String name;

    @ApiModelProperty("模板类型")
    private String screenType;

    @ApiModelProperty("模板高度")
    private Integer height;

    @ApiModelProperty("模板宽度")
    private Integer width;

    @ApiModelProperty("上传背景图时返回的文件名")
    private String blocks;

    @ApiModelProperty("上传背景图时返回的文件名")
    private String path;

    @ApiModelProperty(value = "模板底图是否共享 0-否 1-是")
    private Integer isShared;

    @ApiModelProperty("创建人Id")
    private String userId;

    @ApiModelProperty("是否默认模板")
    private Boolean common;

    @ApiModelProperty("模板支持的颜色")
    private String colorName;

}
