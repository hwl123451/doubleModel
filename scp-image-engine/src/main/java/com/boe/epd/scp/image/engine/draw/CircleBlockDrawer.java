package com.boe.epd.scp.image.engine.draw;

import com.boe.epd.scp.image.engine.block.CircleBlock;
import com.boe.epd.scp.image.engine.block.RectangleBlock;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @author 10064858
 * @date 2024/2/21 10:40
 */
@Component
public class CircleBlockDrawer implements BlockDrawer<CircleBlock> {
    @Override
    public void draw(BufferedImage image, CircleBlock block) {
        Graphics2D graphics = (Graphics2D) image.getGraphics();
        Integer color = block.getColor();
        Integer x = block.getX();
        Integer y = block.getY();
        Integer radius = block.getRadius();
        Integer borderWidth = block.getBorderWidth();
        graphics.setColor(new Color(color));
        int width = radius * 2;
        int height = radius * 2;
        graphics.setStroke(new BasicStroke(borderWidth));
        graphics.drawOval(x, y, width, height);
        Integer fillColor = block.getFillColor();
        if (fillColor != null) {
            graphics.setColor(new Color(fillColor));
            graphics.fillOval(x, y, width - 2 * borderWidth, height - 2 * borderWidth);
        }
        graphics.dispose();
    }
}
