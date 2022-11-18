package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Getter
@Setter
@ApiModel("分页请求")
public class PageCriteria {

    @ApiModelProperty(value = "页码", required = true, example = "1")
    protected Integer pageNum;

    @ApiModelProperty(value = "页大小", required = true, example = "10")
    protected Integer pageSize;

    public PageCriteria(Integer num, Integer size) {
        this.pageNum = num == null || num <= 0 ? 1 : num;
        this.pageSize = size == null || size <= 0 ? 10 : size;
    }

    public PageCriteria() {
        this.pageNum = 1;
        this.pageSize = 10;
    }
}
