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
 * @date 2022/5/11 14:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpgradePackageEntity {
    /**
     * 主键id
     */
    private Integer id;

    /**
     * 版本号
     */
    private String version;

    /**
     * 类型
     */
    private String type;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String userId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 是否可用
     */
    private Integer isValid;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;


    private String fwType;

    private String deviceType;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime updateTime;
}
