package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@Data
public class TemplatePageCriteria extends PageCriteria {

    @ApiModelProperty(value = "模板名称", required = false, example = "蓝牙模板1")
    private String name;

    @ApiModelProperty(value = "模板类型", required = false, example = "BLE_74")
    private String screenType;

    @ApiModelProperty(value = "用户ID列表", required = false)
    private List<String> userIds;

}
