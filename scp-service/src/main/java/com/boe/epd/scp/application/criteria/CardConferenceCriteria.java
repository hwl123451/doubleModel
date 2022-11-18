package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/3/30
 */
@Data
public class CardConferenceCriteria extends PageCriteria{

    @ApiModelProperty(value = "设备名称", required = false, example = "wifi设备")
    private String name;

    @ApiModelProperty(value = "设备id", required = false, example = "05CAF5328")
    private String mac;

    @ApiModelProperty(value = "设备尺寸", required = false, example = "BLE_74")
    private String screenType;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间", required = true, example = "2020-01-01 01:22:33")
    private Date startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间", required = true, example = "2020-01-30 23:22:33")
    private Date endTime;

    @ApiModelProperty(value = "角色权限 - 前端不传", required = false)
    private List<String> userIds;

    @ApiModelProperty(value = "apMac - 前端不传", required = false)
    private List<String> apMacs;

}
