package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Future;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * @author caoxuhao
 */
@Data
public class ConferenceCriteria {

    @ApiModelProperty(value = "会议名称", required = true, example = "XX讨论会")
    @NotBlank(message = "会议名称不能为空")
    private String name;

    @ApiModelProperty(value = "参会人数", required = true, example = "1")
    @Max(value = 1000,message = "参会人数不能超过1000")
    private Integer participantCount;

    @ApiModelProperty(value = "开始时间", required = true, example = "2020-01-01 01:22:33")
    @Future
    private Date startTime;

    @ApiModelProperty(value = "结束时间", required = true, example = "2020-01-01 01:33:44")
    @Future
    private Date endTime;

    @ApiModelProperty(value = "预约人", required = true, example = "齐明南")
    @NotBlank
    private String bookerName;

    @ApiModelProperty(value = "联系电话", required = true, example = "12345678901")
    @NotBlank
    private String phone;

    @ApiModelProperty(value = "会议室id", required = true, example = "1")
    private Integer roomId;

    @ApiModelProperty(value = "会议备注", example = "需要果盘")
    private String remark;

}
