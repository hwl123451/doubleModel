package com.boe.epd.scp.repository.bo.card;

import lombok.Builder;
import lombok.Data;

/**
 * @author 10064858
 * @date 2024/3/6 11:10
 */

@Data
@Builder
public class RefreshCardBo {
    private String mac;
    private String cardType;
    private Integer packLen;
}
