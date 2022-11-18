package com.boe.epd.scp.repository.bo.card;

import lombok.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IdMacBo {
    private String id;
    private String mac;
}
