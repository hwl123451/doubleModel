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
public class PictureLibraryCriteria {

    @ApiModelProperty(value = "主键id", required = true, example = "1")
    private Integer id;

    @ApiModelProperty(value = "图片名称", required = true, example = "图片名称")
    private String name;

}
