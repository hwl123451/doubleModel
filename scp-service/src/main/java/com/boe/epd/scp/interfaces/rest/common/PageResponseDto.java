package com.boe.epd.scp.interfaces.rest.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Data
@Builder
@ApiModel("分页相应结果")
public class PageResponseDto<T> {
    @ApiModelProperty("总数")
    private Long total;
    @ApiModelProperty("当前页")
    private Integer current;
    @ApiModelProperty("列表")
    private List<T> list;
}
