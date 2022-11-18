package com.boe.epd.scp.interfaces.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/5 9:49
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardBindAo {
    private Integer total;
    private Integer success;
}
