package com.boe.epd.scp.image.engine.block;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum TextArea {
    /**
     *
     */
    HORIZONTAL(0), VERTICAL(1),
    HORIZONTAL_LEFT(2), HORIZONTAL_RIGHT(3), HORIZONTAL_CENTER(4);

    private final Integer area;

    TextArea(Integer area) {
        this.area = area;
    }

    public static TextArea getInstance(Integer area) {
        for (TextArea ta : TextArea.values()) {
            if (ta.area.equals(area)) {
                return ta;
            }
        }
        return HORIZONTAL;
    }

    public Integer getArea() {
        return area;
    }
}
