package com.boe.epd.scp.interfaces.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewDeviceDto {

	private Integer id;

	private String apMac;

	private String battery;

	private String rssi;

	private String screenType;

	private String mac;

	private String status;

	private LocalDateTime reportTime;
}
