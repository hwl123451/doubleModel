package com.boe.epd.scp.image.engine.block.dynamic;

import org.apache.commons.lang3.StringUtils;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface DynamicSource {
    static DynamicSource getInstance(String source) {
        if (StringUtils.isNotEmpty(source)) {
            if (source.startsWith("conferenceRoom")) {
                return ConferenceRoomDynamicSource.getInstance(source);
            } else if (source.startsWith("conferenceStatus")) {
                return ConferenceStatusDynamicSource.getInstance(source);
            } else if (source.startsWith("conference")) {
                return ConferenceDynamicSource.getInstance(source);
            } else if (source.startsWith("doorplate")) {
                return DoorplateDynamicSource.getInstance(source);
            }
        }
        return null;
    }

    String getSource();
}
