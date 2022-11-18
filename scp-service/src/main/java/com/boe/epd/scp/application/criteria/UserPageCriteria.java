package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/17 15:56
 */
@Data
@Builder
public class UserPageCriteria extends PageCriteria {

    @ApiModelProperty(value = "所属角色", example = "1超级管理员 2平台管理员 3普通管理员 4普通用户")
    private Integer roleId;

    @ApiModelProperty(value = "用户名", example = "songliang")
    private String username;

}
