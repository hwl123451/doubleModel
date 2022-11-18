package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/2/15 16:39
 */
@Data
@Builder
public class PictureLibraryPageCriteria extends PageCriteria {

    @ApiModelProperty(value = "图片名称", example = "图片名称")
    private String name;

    @ApiModelProperty(value = "是否共享 0-否 1-是", example = "0")
    private Integer isShared;

    @ApiModelProperty(value = "图片尺寸")
    private String size;

}
