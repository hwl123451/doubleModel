package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;


/**
 * @author JessieLzx
 * @since  2022/1/18
 */
@Data
public class DoorplateTemplatePageCriteria extends PageCriteria {

    @ApiModelProperty(value = "WIFI门牌模板名称", required = false, example = "门牌模板1")
    private String name;

    @ApiModelProperty(value = "WIFI门牌模板类型", required = false, example = "7.4")
    private String screenType;

    @ApiModelProperty(value = "角色权限", required = false)
    private List<String> userIds;

}
