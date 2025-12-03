package com.boe.epd.scp.repository.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/13 8:58
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpgradeHistoryEntity {
    /**
     * 主键id
     */
    private Integer id;

    /**
     * 版本号
     */
    private String version;

    /**
     * mac
     */
    private String mac;

    /**
     * 创建人
     */
    private String userId;


    /**
     * 状态
     */
    private Integer status;

    private Integer upgradePackageId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime updateTime;
}
