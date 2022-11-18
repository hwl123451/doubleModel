package com.boe.epd.scp.image.engine.block;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface Block {
    BlockType getType();

    Integer getX();

    Integer getY();
}
