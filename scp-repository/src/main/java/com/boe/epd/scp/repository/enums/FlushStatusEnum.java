package com.boe.epd.scp.repository.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author panhong
 * @date 2022/2/15 17:05
 */
@Getter
@AllArgsConstructor
public enum FlushStatusEnum {

    A(0, "a"),
    B(1, "b"),
    AB(2, "ab");

    private Integer type;
    private String value;

    public static String getValue(Integer type) {
        FlushStatusEnum[] flushStatusEnums = values();
        for (FlushStatusEnum flushStatusEnum : flushStatusEnums) {
            if (flushStatusEnum.type().equals(type)) {
                return flushStatusEnum.value();
            }
        }
        return null;
    }

    private Integer type() {
        return this.type;
    }

    private String value() {
        return this.value;
    }

}
