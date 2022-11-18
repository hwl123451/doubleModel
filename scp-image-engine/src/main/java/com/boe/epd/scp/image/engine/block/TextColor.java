package com.boe.epd.scp.image.engine.block;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum TextColor {
    /**
     *
     */
    WHITE(0), BLACK(1), RED(2);

    private final Integer color;

    TextColor(Integer color) {
        this.color = color;
    }

    public Integer getColor() {
        return color;
    }

    public static TextColor getInstance(Integer color) {
        for (TextColor tc : TextColor.values()) {
            if (tc.color.equals(color)) {
                return tc;
            }
        }
        return BLACK;
    }
}
