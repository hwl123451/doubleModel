package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 10064858
 * @date 2022/11/21 11:26
 */

@ApiModel("TemplateTypeDto")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateTypeDto {
    @ApiModelProperty(value = "主键id", example = "0")
    private Integer id;
    @ApiModelProperty(value = "模板类型", example = "BLE_74")
    private String screenType;
    @ApiModelProperty(value = "尺寸名称", example = "7.4")
    private String sizeName;
    @ApiModelProperty(value = "模板宽", example = "800")
    private Integer width;
    @ApiModelProperty(value = "模板高", example = "480")
    private Integer height;
    @ApiModelProperty(value = "模板颜色名称", example = "BWR")
    private String colorName;
    @ApiModelProperty(value = "模板包含的颜色值", example = "[{\"name\":\"白色;white\",\"value\":-1},{\"name\":\"黑色;black\",\"value\":-16777216},{\"name\":\"红色;red\",\"value\":-65536}]")
    private String colorValue;
    @ApiModelProperty(value = "当前模板可用的设备类型", example = "CB_074")
    private String cardType;
}
