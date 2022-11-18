package com.boe.epd.scp.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/17 13:48
 */
@Data
public class DocumentDto {
    @ApiModelProperty("id")
    private Integer id;

    @ApiModelProperty("名称")
    private String title;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;

    @ApiModelProperty("文件名")
    private String fileName;

    @ApiModelProperty("url")
    private String url;
}
