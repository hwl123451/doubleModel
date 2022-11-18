package com.boe.epd.scp.repository.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author panhong
 * @date 2022/2/15 17:05
 */
@Getter
@AllArgsConstructor
public enum MeetingCardsStatusEnum {

    WAIT(0,"待刷新"),
    FLUSHING(1,"刷新中"),
    SUCCESS(2,"成功"),
    FAIL(3,"失败");

    private Integer type;
    private String desc;

}
