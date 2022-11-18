package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@Data
public class HelloWorldQo {
    private String name;
    private Long startTimestamp;
    private Long endTimestamp;
}
