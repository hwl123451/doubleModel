package com.boe.epd.scp.repository.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author panhong
 * @date 2022/1/19 15:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApEntity {

    /**
     * 主键id
     */
    private String id;

    /**
     * 设备id
     */
    private String imei;

    /**
     * 状态 1-在线 2-离线
     */
    private Integer status;

    /**
     * 备注
     */
    private String tips;

    /**
     * 版本
     */
    private String v;

    /**
     * 上报时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime reportTime;

    /**
     * 创建人
     */
    private String userId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;

}
