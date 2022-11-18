package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/10 11:23
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDeviceDto {
    @ApiModelProperty("设备类型 1-门牌 2-桌牌")
    private Integer type;
    /**
     * 设备名称
     */
    @ApiModelProperty("设备名称")
    private String name;

    /**
     * 设备状态
     */
    @ApiModelProperty("设备状态 1-已刷新 2-未刷新")
    private Integer status;
}
