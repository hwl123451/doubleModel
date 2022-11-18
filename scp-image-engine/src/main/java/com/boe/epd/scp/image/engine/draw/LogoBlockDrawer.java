package com.boe.epd.scp.image.engine.draw;

import com.boe.epd.scp.image.engine.ImageEngineException;
import com.boe.epd.scp.image.engine.block.BufferedImageBlock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class LogoBlockDrawer implements BlockDrawer<BufferedImageBlock> {
    @Override
    public void draw(BufferedImage image, BufferedImageBlock block) throws ImageEngineException {
        try {
            Graphics graphics = image.getGraphics();
            int x = block.getX();
            int y = block.getY();
            float w = block.getWidth();
            float h = block.getHeight();
            graphics.drawImage(block.getBufferedImage(), x, y, (int) w, (int) h, null);
        } catch (Exception ex) {
            log.error("Draw logo block error", ex);
            throw new ImageEngineException(ex);
        }
    }
}
