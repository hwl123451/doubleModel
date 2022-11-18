package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author JessieLzx
 * @since  2022/2/9
 */
@Data
public class PlatformSettingDto {

    @ApiModelProperty(value = "主键id")
    private Integer id;

    @ApiModelProperty(value = "项目标题")
    private String title;

    @ApiModelProperty(value = "LOGO路径")
    private String logo;

}
