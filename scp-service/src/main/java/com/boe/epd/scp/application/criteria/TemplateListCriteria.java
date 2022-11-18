package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/2/16
 */
@Data
public class TemplateListCriteria {

    @ApiModelProperty(value = "模板名称", required = false, example = "蓝牙模板1")
    private String name;

    @ApiModelProperty(value = "角色权限 - 前端不传", required = false)
    private List<String> userIds;

}
