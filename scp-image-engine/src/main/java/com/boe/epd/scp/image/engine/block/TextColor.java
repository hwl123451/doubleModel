package com.boe.epd.scp.image.engine.block;

import java.awt.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum TextColor {
    /**
     *
     */
    WHITE(Color.WHITE.getRGB()), BLACK(Color.BLACK.getRGB()), RED(Color.RED.getRGB()),
    BLUE(Color.BLUE.getRGB()), GREEN(Color.GREEN.getRGB()), YELLOW(Color.YELLOW.getRGB()),
    ORANGE(new Color(255, 128, 0).getRGB());

    private final Integer color;

    TextColor(Integer color) {
        this.color = color;
    }

    public Integer getColor() {
        return color;
    }

    public static TextColor getInstance(Integer color) {
//        return new TextColor(color);

        for (TextColor tc : TextColor.values()) {

            if (!tc.color.equals(color)) {
                continue;
            }

            return tc;
        }

        if (color == 0) {
            return WHITE;
        }
        if (color == 1) {
            return BLACK;
        }
        if (color == 2) {
            return RED;
        }
        return BLACK;

    }
}
