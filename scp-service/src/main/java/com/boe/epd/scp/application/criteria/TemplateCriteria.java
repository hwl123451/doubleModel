package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@Data
public class TemplateCriteria {

    @ApiModelProperty(value = "主键(添加不传，更新必传)", required = false, example = "002d861f6d4fa9991fc6ba176daf0cd4")
    private String id;

    @ApiModelProperty(value = "模板名称", required = true, example = "蓝牙模板1")
    @NotBlank(message = "蓝牙模板名称不能为空")
    private String name;

    @ApiModelProperty(value = "模板类型", required = true, example = "BLE_74,BLE_122,WIFI_74,WIFI_97,WIFI_122")
    @NotBlank(message = "模板类型不能为空")
    private String screenType;

    @ApiModelProperty(value = "模板高度", required = true, example = "480")
    @NotNull(message = "高度不能为空")
    private Integer height;

    @ApiModelProperty(value = "模板宽度", required = true, example = "800")
    @NotNull(message = "模板宽度不能为空")
    private Integer width;

    @ApiModelProperty(value = "模板对应的样式", required = false)
    private String blocks;

    @ApiModelProperty(value = "模板底图路径", required = true)
    @NotNull(message = "模板底图路径不能为空")
    private String path;

    @ApiModelProperty(value = "模板底图是否共享 0-否 1-是", required = true)
    @NotNull(message = "模板底图是否共享不能为空")
    private Integer isShared;

    @ApiModelProperty(value = "模板更新时底图是否变化", required = false, example = "true")
    private Boolean isUpdated;

    @ApiModelProperty(value = "用户id", required = false, example = "true")
    private String userId;

    @ApiModelProperty(value = "模板支持的颜色", required = false, example = "BWR")
    private String colorName;
}
