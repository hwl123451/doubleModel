package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * @author panhong
 * @date 2022/1/14 15:31
 */
@Data
@Builder
public class ConferenceRoomCriteria {

    @ApiModelProperty(value = "主键id")
    private Integer id;

    @ApiModelProperty(value = "会议室名称", required = true, example = "测试会议室")
    @NotBlank(message = "会议室名称不能为空")
    @Size(max = 30, message = "会议室名称不超过30个字")
    private String roomName;

    @ApiModelProperty(value = "会议室类型 1-大型 2-中型 3-小型", required = true, example = "1")
    @NotNull(message = "会议室类型不能为空")
    @Range(min = 1, max = 3, message = "会议类型为1-3之间")
    private Integer type;

    @ApiModelProperty(value = "容纳人数", example = "10")
    private Integer capacity;

    @ApiModelProperty(value = "会议室位置", example = "CTO大楼-3层")
    private String address;

    @ApiModelProperty(value = "会议室负责人", example = "张三")
    private String contact;

    @ApiModelProperty(value = "联系电话", example = "13588888888")
    private String contactPhone;

    @ApiModelProperty(value = "门牌模板ids")
    private List<Integer> doorplateTemplateIds;

    @ApiModelProperty(value = "设备")
    private List<Device> devices;

    @ApiModelProperty(value = "会议室配置", example = "{\"devices\":[\"电视\",\"投影仪\"]}")
    private String roomConfig;

    @Data
    public static class Device {

        @ApiModelProperty(value = "设备id", example = "123")
        private String id;

        @ApiModelProperty(value = "设备类型", example = "1-wifi 2-蓝牙")
        private Integer type;

    }
}
