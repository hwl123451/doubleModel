package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class ConferenceTemplateAndCardsCriteria {

    @ApiModelProperty(value = "会议id", required = true, example = "1")
    private Integer conferenceId;

    @ApiModelProperty(value = "蓝牙设备模板主键", required = false, example = "001ab34e36670e772fa9316f2645f102")
    private String templateId;

    @ApiModelProperty(value = "提前刷新时间（单位分钟）", required = true, example = "10")
    private Integer preFlushTime;

    @ApiModelProperty(value = "设备列表", required = false)
    private List<ConferenceCardCriteria> cards;

}
