package com.boe.epd.scp.application.criteria;

import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class ConferenceCardCriteria {

    @ApiModelProperty(value = "蓝牙设备主键", required = true, example = "00523fae71f05f113a89e45c0d6b1055")
    private String cardId;

    @ApiModelProperty(value = "模板参数", required = false)
    private List<String> templateParams;

    @ApiModelProperty(value = "刷新状态 0:A面 1:B 2:AB", required = true, example = "0")
    private Integer flushStatus;

}
