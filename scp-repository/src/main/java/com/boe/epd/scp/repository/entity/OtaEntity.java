package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtaEntity {
    /**
     * 主键id
     */
    private Integer id;
    private Integer userId;
    private String version;
    private String description;
    private String fileName;
    private String filePathName;
    private String epdSize;
    private String fwType;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
