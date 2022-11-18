package com.boe.epd.scp.device.broker.ap;

import lombok.*;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RefreshCardPicturePayload {
    private List<String> targetMacList;
    private String side;
    private String pictureUrl;
}
