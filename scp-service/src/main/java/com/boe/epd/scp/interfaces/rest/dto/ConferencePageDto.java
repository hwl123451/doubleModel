package com.boe.epd.scp.interfaces.rest.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConferencePageDto {

    @ApiModelProperty("会议室id")
    private Integer roomId;

    @ApiModelProperty("会议室名")
    private String roomName;

    @ApiModelProperty("会议室配置")
    private String roomConfig;

    @ApiModelProperty("会议列表")
    private List<ConferenceListDto> list;

}
