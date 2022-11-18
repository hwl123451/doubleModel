package com.boe.epd.scp.repository.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/18 9:32
 */
@Getter
@AllArgsConstructor
public enum FlushStateEnum {
    FLUSHED(1, "已刷新"),
    UN_FLUSHED(2, "未刷新");

    private Integer type;
    private String value;
}
