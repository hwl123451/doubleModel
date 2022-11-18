package com.boe.epd.scp.repository.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author panhong
 * @date 2022/2/15 17:05
 */
@Getter
@AllArgsConstructor
public enum PictureLibrarySharedEnum {

    NOT_SHARED(0, "未共享"),
    SHARED(1, "已共享");

    private Integer type;
    private String desc;

}
