package com.boe.epd.scp.image.engine.block.dynamic;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum DoorplateDynamicSource implements DynamicSource {
    /**
     *
     */
    NONE("none"), DOORPLATE_BATTERY("doorplateBattery");

    private final String source;

    DoorplateDynamicSource(String source) {
        this.source = source;
    }

    public static DoorplateDynamicSource getInstance(String source) {
        for (DoorplateDynamicSource ds : DoorplateDynamicSource.values()) {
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
