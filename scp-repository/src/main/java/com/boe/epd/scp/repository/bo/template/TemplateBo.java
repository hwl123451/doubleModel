package com.boe.epd.scp.repository.bo.template;

import lombok.*;

/**
 * @author JessieLzx
 * @since  2022/2/25
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class TemplateBo {

    private String id;

    private String name;

    private String screenType;

    private Integer height;

    private Integer width;

    private String blocks;

    private String path;

    private Integer isShared;

    private String userId;

    private Boolean common;

    private String colorName;

}
