package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/17 14:36
 */
@ApiModel("ConferenceRoom")
@Builder
@Data
public class ConferenceRoomDto {

    @ApiModelProperty("主键id")
    private Integer id;

    @ApiModelProperty("会议室名称")
    private String roomName;

    @ApiModelProperty("会议室类型 1-大型 2-中型 3-小型")
    private Integer type;

    @ApiModelProperty("容纳人数")
    private Integer capacity;

    @ApiModelProperty("会议室位置")
    private String address;

    @ApiModelProperty("会议室配置")
    private String roomConfig;

    @ApiModelProperty("会议室负责人")
    private String contact;

    @ApiModelProperty("联系电话")
    private String contactPhone;

    @ApiModelProperty("绑定门牌的mac")
    private List<String> deviceMacs;

}
