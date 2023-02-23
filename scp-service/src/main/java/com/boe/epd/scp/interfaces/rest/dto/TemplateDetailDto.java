package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author JessieLzx
 * @since  2022/2/16
 */
@ApiModel("TemplateDetailDto")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDetailDto {

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("上传背景图时返回的文件名")
    private String path;

    @ApiModelProperty("模板对应的样式")
    private String blocks;

    @ApiModelProperty(value = "模板底图是否共享 0-否 1-是")
    private Integer isShared;

    @ApiModelProperty("模板高度")
    private Integer height;

    @ApiModelProperty("模板宽度")
    private Integer width;

    @ApiModelProperty("创建人Id")
    private String userId;

    @ApiModelProperty("设备尺寸")
    private String screenType;

    @ApiModelProperty("模板支持的颜色")
    private String colorName;

}
