package com.boe.epd.scp.image.engine.block;

import java.io.File;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface ImageBlock extends Block {
    Integer getHeight();

    Integer getWidth();

    String getPath();
}
