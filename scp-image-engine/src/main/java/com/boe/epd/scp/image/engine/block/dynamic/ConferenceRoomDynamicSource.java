package com.boe.epd.scp.image.engine.block.dynamic;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum ConferenceRoomDynamicSource implements DynamicSource {
    /**
     *
     */
    NONE("none"), CONFERENCE_ROOM_NAME("conferenceRoomName"), CONFERENCE_ROOM_ID("conferenceRoomId"),
    CONFERENCE_ROOM_STATUS("conferenceRoomStatus");

    private final String source;

    ConferenceRoomDynamicSource(String source) {
        this.source = source;
    }

    public static ConferenceRoomDynamicSource getInstance(String source) {
        for (ConferenceRoomDynamicSource ds : ConferenceRoomDynamicSource.values()) {
            if (ds.source.equals(source)) {
                return ds;
            }
        }
        return NONE;
    }

    @Override
    public String getSource() {
        return source;
    }
}
