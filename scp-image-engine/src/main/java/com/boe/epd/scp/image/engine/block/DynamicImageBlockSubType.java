package com.boe.epd.scp.image.engine.block;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum DynamicImageBlockSubType {
    /**
     *
     */
    UNKNOWN(-1), CONFERENCE_ROOM_QRCODE(1), DOORPLATE_BATTERY(2);

    private final Integer type;

    DynamicImageBlockSubType(Integer type) {
        this.type = type;
    }

    public static DynamicImageBlockSubType getInstance(Integer type) {
        for (DynamicImageBlockSubType subType : DynamicImageBlockSubType.values()) {
            if (subType.type.equals(type)) {
                return subType;
            }
        }
        return UNKNOWN;
    }

    public Integer getType() {
        return type;
    }
}
