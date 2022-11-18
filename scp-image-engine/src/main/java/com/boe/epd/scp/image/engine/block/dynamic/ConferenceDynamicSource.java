package com.boe.epd.scp.image.engine.block.dynamic;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum ConferenceDynamicSource implements DynamicSource {

    /**
     *
     */
    NONE("none"), CONFERENCE_TIME("conferenceTime"), CONFERENCE_SUBJECT("conferenceSubject"),
    CONFERENCE_BOOKING_USER("conferenceBookingUser"), CONFERENCE_BOOKING_PHONE("conferenceBookingPhone");

    private final String source;

    ConferenceDynamicSource(String source) {
        this.source = source;
    }

    public static ConferenceDynamicSource getInstance(String source) {
        for (ConferenceDynamicSource ds : ConferenceDynamicSource.values()) {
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
