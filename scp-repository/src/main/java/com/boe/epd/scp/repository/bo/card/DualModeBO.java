package com.boe.epd.scp.repository.bo.card;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DualModeBO {
	private Integer id;

	private String mac;

	private String battery;

	private String screenType;

	private String status;

	private String rssi;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private LocalDateTime reportTime;
}
