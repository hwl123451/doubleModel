package com.boe.epd.scp.repository.bo.card;

import lombok.*;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/10 15:48
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeviceInfoBo {
    private String id;
    private String mac;
    private String name;
    private String status;
}
