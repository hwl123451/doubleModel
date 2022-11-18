package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/17 13:38
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentEntity {
    private Integer id;
    private String title;
    private String fileName;
    private LocalDateTime createTime;
    private String url;
    private String lang;
}
