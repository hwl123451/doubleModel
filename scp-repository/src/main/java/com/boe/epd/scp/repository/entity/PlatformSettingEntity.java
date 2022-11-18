package com.boe.epd.scp.repository.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author JessieLzx
 * @since  2022/2/8
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformSettingEntity {

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 项目标题
     */
    private String title;

    /**
     * LOGO路径
     */
    private String logo;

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
