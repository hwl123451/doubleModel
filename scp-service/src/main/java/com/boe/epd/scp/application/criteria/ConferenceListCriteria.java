package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author caoxuhao
 */
@Builder
@Data
public class ConferenceListCriteria extends PageCriteria{

    @ApiModelProperty(value = "会议室位置", required = false, example = "1号楼")
    private String address;

    @ApiModelProperty(value = "会议室类型 1-大型 2-中型 3-小型", required = false, example = "1")
    private Integer type;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间", required = true, example = "2020-01-01 01:22:33")
    private Date startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间", required = true, example = "2020-01-30 23:22:33")
    private Date endTime;

}
