package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

/**
 * @author panhong
 * @date 2022/2/16 10:03
 */
@Builder
@Data
public class PictureLibraryQo {

    private Integer id;
    private String name;
    private Integer isShared;
    private String userId;
    private String size;
    private String path;
}
