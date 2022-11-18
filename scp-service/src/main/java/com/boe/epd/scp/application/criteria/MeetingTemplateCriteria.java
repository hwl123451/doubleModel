package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author panhong
 * @date 2022/1/21 14:48
 */
@Data
@Builder
public class MeetingTemplateCriteria {

    @ApiModelProperty(value = "主键id")
    private String id;

    @ApiModelProperty(value = "任务名称")
    @NotBlank(message = "任务名称不能为空")
    private String name;

    @ApiModelProperty(value = "模板id")
    private String templateId;

    private List<CardTemplateCriteria> cards;

    @Data
    public static class CardTemplateCriteria {

        @ApiModelProperty(value = "蓝牙设备id")
        @NotBlank(message = "蓝牙设备id不能为空")
        private String id;

        @ApiModelProperty(value = "蓝牙设备mac")
        @NotBlank(message = "蓝牙设备mac不能为空")
        private String mac;

        @ApiModelProperty(value = "蓝牙设备名称")
        @NotBlank(message = "蓝牙设备名称不能为空")
        private String name;

        @ApiModelProperty(value = "蓝牙设备模板参数")
        private List<String> params;

    }

}
