package com.boe.epd.scp.repository.bo.card;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CardWithDualModeBO {

	private String id;

	private String mac;

	private String apMac;

	private String bleSignal;

	private String wifiSignal;

	private String name;

	private String screenType;

	private String version;

	private String status;

	private String fwType;

	private String createBy;

	private String bleBattery;

	private String wifiBattery;
	private String battery;
	private Integer offline;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private LocalDateTime createTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private LocalDateTime bleReportTime;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private LocalDateTime wifiReportTime;
}
