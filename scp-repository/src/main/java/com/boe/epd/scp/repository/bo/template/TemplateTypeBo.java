package com.boe.epd.scp.repository.bo.template;

import lombok.*;

/**
 * @author 10064858
 * @date 2022/11/21 14:08
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class TemplateTypeBo {

    private Integer id;

    private String screenType;

    private String sizeName;

    private Integer width;

    private Integer height;

    private String colorName;

    private String colorValue;

    private String cardType;

    private Integer packLen;

    private Integer compressVer;

    private Integer mode;
}
