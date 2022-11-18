package com.boe.epd.scp.repository.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author panhong
 * @date 2022/2/15 17:05
 */
@Getter
@AllArgsConstructor
public enum CardTypeEnum {

    BLUE_74(2, "BLE_74"),
    BLUE_122(1, "BLE_122");

    private Integer type;
    private String value;

    public static String getValue(Integer type) {
        CardTypeEnum[] flushStatusEnums = values();
        for (CardTypeEnum flushStatusEnum : flushStatusEnums) {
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
