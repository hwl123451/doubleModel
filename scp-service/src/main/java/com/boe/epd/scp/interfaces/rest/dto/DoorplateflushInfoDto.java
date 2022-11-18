package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/2/21 11:06
 */
@Data
public class DoorplateflushInfoDto {

    @ApiModelProperty("刷新任务id")
    private Integer doorplateFlushId;

    @ApiModelProperty("wifi设备id")
    private Integer doorplateId;

    @ApiModelProperty("设备名称")
    private String name;

    @ApiModelProperty(value = "刷新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime flushTime;

    @ApiModelProperty("刷新状态 0刷新中 1刷新中 2成功 3失败")
    private Integer status;

    @ApiModelProperty("mac")
    private String mac;
}
