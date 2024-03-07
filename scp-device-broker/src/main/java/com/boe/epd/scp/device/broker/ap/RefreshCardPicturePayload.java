package com.boe.epd.scp.device.broker.ap;

import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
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
    private List<RefreshCardBo> targetMacList;
    private String side;
    private String pictureUrl;
}
