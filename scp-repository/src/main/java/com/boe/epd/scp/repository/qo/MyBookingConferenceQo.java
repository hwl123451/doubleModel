package com.boe.epd.scp.repository.qo;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author caoxuhao
 */
@Data
public class MyBookingConferenceQo {

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    //@ApiModelProperty(value = "开始时间", required = true, example = "2020-01-01 01:22:33")
    private Date startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    //@ApiModelProperty(value = "结束时间", required = true, example = "2020-01-30 23:22:33")
    private Date endTime;
}
