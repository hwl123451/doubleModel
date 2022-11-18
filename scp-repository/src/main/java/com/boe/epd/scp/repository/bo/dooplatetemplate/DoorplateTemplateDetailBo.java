package com.boe.epd.scp.repository.bo.dooplatetemplate;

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
public class DoorplateTemplateDetailBo {

    private String id;

    private String path;

    private String blocks;

    private Integer isShared;

    private Integer height;

    private Integer width;

    private String userId;

}


