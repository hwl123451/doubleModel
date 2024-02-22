package com.boe.epd.scp.image.engine.block;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum BlockType {
    /**
     *
     */
    UNKNOWN(-1), TEXT(0), BACKGROUND(1), LOGO(2), TABLE(3), DYNAMIC_TEXT(4), DYNAMIC_IMAGE(5), RECTANGLE(6), CIRCLE(7),
    PREVIEW(9);

    private final Integer type;

    BlockType(Integer type) {
        this.type = type;
    }

    public static BlockType getInstance(Integer type) {
        for (BlockType bt : BlockType.values()) {
            if (bt.type.equals(type)) {
                return bt;
            }
        }
        return UNKNOWN;
    }

    public Integer getType() {
        return type;
    }
}
