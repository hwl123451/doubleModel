package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.QrCodeImageBlock;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class QrCodeDynamicImageHandler<S> implements DynamicImageHandler<S, QrCodeImageBlock> {

    private static final String U_SEPERATOR = "?";
    private static final String P_KV_SEPERATOR = "=";
    private static final String P_SEPERATOR = "&";
    private static final String HTTP_SCHEMA_PREFIX = "http://";
    private static final String HTTPS_SCHEMA_PREFIX = "https://";

    @Override
    public void handle(DynamicSource source, S sourceObj, QrCodeImageBlock targetObj) {
        if (sourceObj == null || targetObj == null) {
            return;
        }
        String content = targetObj.getContent();
        if (StringUtils.isEmpty(content)) {
            return;
        }
        if (content.startsWith(HTTP_SCHEMA_PREFIX) || content.startsWith(HTTPS_SCHEMA_PREFIX)) {
            if (!content.contains(U_SEPERATOR)) {
                return;
            }
            String[] sections = content.split("\\" + U_SEPERATOR);
            String[] pSections = sections[1].split(P_SEPERATOR);
            StringBuilder builder = new StringBuilder();
            for (String p : pSections) {
                if (p.contains(P_KV_SEPERATOR)) {
                    builder.append(p).append(P_SEPERATOR);
                    continue;
                }
                DynamicSource dynamicSource = DynamicSource.getInstance(p);
                if (dynamicSource instanceof ConferenceRoomDynamicSource) {
                    ConferenceRoomDynamicSource conferenceRoomDynamicSource = (ConferenceRoomDynamicSource) dynamicSource;
                    if (conferenceRoomDynamicSource == ConferenceRoomDynamicSource.CONFERENCE_ROOM_ID) {
                        if (sourceObj instanceof ConferenceRoomEntity) {
                            builder.append(p).append(P_KV_SEPERATOR)
                                    .append(((ConferenceRoomEntity) sourceObj).getId()).append(P_SEPERATOR);
                        }
                    }
                }
            }
            targetObj.setContent(sections[0] + U_SEPERATOR + builder.substring(0, builder.length() - 1));
        }
    }
}
