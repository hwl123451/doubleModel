package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/9 19:07
 */
@ApiModel("h5登录bean")
@Data
public class H5LoginCriteria extends LoginCriteria implements Serializable {
    @ApiModelProperty(value = "会议室id")
    private Integer conferenceRoomId;
}
