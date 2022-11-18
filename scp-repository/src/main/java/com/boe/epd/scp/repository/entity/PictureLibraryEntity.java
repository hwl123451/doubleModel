package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author panhong
 * @date 2022/2/15 16:49
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PictureLibraryEntity extends BaseEntitiy {

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 图片名称
     */
    private String name;

    /**
     * 图片路径
     */
    private String path;

    /**
     * 是否共享 0-否 1-是
     */
    private Integer isShared;

    /**
     * 图片尺寸
     */
    private String size;

}
