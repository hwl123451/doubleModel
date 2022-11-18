package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WifiDeviceFlushDetailDeviceDto {

    @ApiModelProperty("设备id")
    private Integer id;

    @ApiModelProperty(value = "设备名称")
    private String name;

    @ApiModelProperty(value = "mac")
    private String mac;

    @ApiModelProperty(value = "设备状态 0离线 1在线")
    private String status;

    @ApiModelProperty(value = "设备尺寸")
    private String epdSizeName;

    @ApiModelProperty(value = "参数")
    private List<String> params;

}
