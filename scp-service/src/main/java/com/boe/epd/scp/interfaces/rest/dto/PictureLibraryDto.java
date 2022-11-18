package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/2/18 15:58
 */
@ApiModel("PictureLibrary")
@Builder
@Data
public class PictureLibraryDto {

    @ApiModelProperty(value = "主键id")
    private Integer id;

    @ApiModelProperty(value = "图片名称")
    private String name;

    @ApiModelProperty(value = "图片路径")
    private String path;

    @ApiModelProperty(value = "创建人")
    protected String userId;

    @ApiModelProperty(value = "图片尺寸")
    protected String size;

}
