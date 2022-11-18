package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author JessieLzx
 * @since  2022/1/18
 */
@Data
public class DoorplateTemplateCriteria {

    @ApiModelProperty(value = "WIFI门牌主键(添加不传，更新必传)", required = false, example = "1")
    private Integer id;

    @ApiModelProperty(value = "WIFI门牌模板名称", required = true, example = "门牌模板1")
    @NotBlank(message = "WIFI门牌模板名称不能为空")
    private String name;

    @ApiModelProperty(value = "WIFI门牌模板类型", required = true, example = "7.4")
    @NotBlank(message = "WIFI门牌模板类型")
    private String screenType;

    @ApiModelProperty(value = "WIFI门牌模板高度", required = true, example = "480")
    @NotNull(message = "WIFI门牌模板高度不能为空")
    private Integer height;

    @ApiModelProperty(value = "WIFI门牌模板宽度", required = true, example = "800")
    @NotNull(message = "WIFI门牌模板宽度不能为空")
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
}
