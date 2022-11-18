package com.boe.epd.scp.image.engine.draw;

import com.boe.epd.scp.image.engine.ImageEngineException;

import java.awt.image.BufferedImage;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface BlockDrawer<T> {
    /**
     * fill block to  the background image
     *
     * @param image background image
     * @param block block to fill
     * @throws ImageEngineException exception thrown by image engine
     */
    void draw(BufferedImage image, T block) throws ImageEngineException;
}
