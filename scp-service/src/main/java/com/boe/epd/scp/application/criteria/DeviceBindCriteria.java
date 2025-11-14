package com.boe.epd.scp.application.criteria;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DeviceBindCriteria {

	@ApiModelProperty(value = "主键id")
	@NotBlank(message = "设备id不能为空")
	private Integer id;

	@ApiModelProperty(value = "双模或蓝牙设备 BLE-蓝牙 DUAL-双模")
	private String type;
}
