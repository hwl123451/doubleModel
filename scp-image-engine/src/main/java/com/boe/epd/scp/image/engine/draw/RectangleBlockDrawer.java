package com.boe.epd.scp.image.engine.draw;

import com.boe.epd.scp.image.engine.block.RectangleBlock;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @author 10064858
 * @date 2024/2/21 10:40
 */
@Component
public class RectangleBlockDrawer implements BlockDrawer<RectangleBlock> {
    @Override
    public void draw(BufferedImage image, RectangleBlock block) {
        Graphics2D graphics = (Graphics2D) image.getGraphics();
        Integer color = block.getColor();
        Integer x = block.getX();
        Integer y = block.getY();
        Integer width = block.getWidth();
        Integer height = block.getHeight();
        Integer borderWidth = block.getBorderWidth();
        graphics.setColor(new Color(color));
        graphics.setStroke(new BasicStroke(borderWidth));
        graphics.drawRect(x, y, width, height);
        Integer fillColor = block.getFillColor();
        if (fillColor != null) {
            graphics.setColor(new Color(fillColor));
            graphics.fillRect(x + borderWidth, y + borderWidth, width - borderWidth, height - borderWidth);
        }
        graphics.dispose();
    }
}
