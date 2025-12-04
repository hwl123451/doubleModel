package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
@Data
public class CardPageCriteria extends PageCriteria {

    @ApiModelProperty(value = "设备名称", required = false, example = "wifi设备")
    private String name;

    @ApiModelProperty(value = "设备id", required = false, example = "05CAF5328")
    private String mac;

    @ApiModelProperty(value = "设备尺寸", required = false, example = "BLE_74")
    private String screenType;

    @ApiModelProperty(value = "设备状态 online:在线 offline:离线", required = false, example = "online")
    private String status;

    @ApiModelProperty(value = "双模设备wifi状态 online:在线 offline:离线", required = false, example = "online")
    private String wifiStatus;

    @ApiModelProperty(value = "角色权限 - 前端不传", required = false)
    private List<String> userIds;

    @ApiModelProperty(value = "apMac - 前端不传", required = false)
    private List<String> apMacs;

    @ApiModelProperty(value = "用户名称", required = false, example = "admin")
    private String userName;

    @ApiModelProperty(value = "设备类型列表", required = false, example = "[CB_074,CC_074]")
    private List<String> cardTypes;
}
