package com.boe.epd.scp.image.engine.block.dynamic;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum ConferenceStatusDynamicSource implements DynamicSource {

    /**
     *
     */
    NONE("none"), CONFERENCE_STATUS("conferenceStatus"), CONFERENCE_SUBJECT("conferenceStatusSubject"),
    CONFERENCE_BOOKING_USER("conferenceStatusBookingUser"), CONFERENCE_BOOKING_PHONE("conferenceStatusBookingPhone");

    private final String source;

    ConferenceStatusDynamicSource(String source) {
        this.source = source;
    }

    public static ConferenceStatusDynamicSource getInstance(String source) {
        for (ConferenceStatusDynamicSource ds : ConferenceStatusDynamicSource.values()) {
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
