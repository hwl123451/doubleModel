package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Getter
@Setter
public class RefreshCardsPictureDto {
    @ApiModelProperty("蓝牙设备MAC列表，MAC格式：AA BB CC 00 11 22")
    private List<String> cards;
    @ApiModelProperty("刷新面，格式：A or B or AB")
    private String side;
    @ApiModelProperty("序列ID，格式：side+时间戳)")
    private String serId;
}
