package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.DrawImageCriteria;
import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.image.engine.draw.CircleBlockDrawer;
import com.boe.epd.scp.image.engine.draw.RectangleBlockDrawer;
import com.boe.epd.scp.image.engine.draw.TextBlockDrawer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

/**
 * @author 10064858
 * @date 2024/2/21 9:46
 */

@Service
@Slf4j
public class ImageProcessApplication {

    @Autowired
    TextBlockDrawer textBlockDrawer;
    @Autowired
    RectangleBlockDrawer rectangleBlockDrawer;
    @Autowired
    CircleBlockDrawer circleBlockDrawer;

    public void drawImage(DrawImageCriteria criteria, HttpServletResponse response) throws IOException {
        Integer width = criteria.getWidth();
        Integer height = criteria.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        List<DrawImageCriteria.Item> items = criteria.getItems();
        for (DrawImageCriteria.Item item : items) {
            Integer type = item.getType();
            if (type == null) {
                continue;
            }
            switch (type) {
                case 0:
                    drawText(image, item);
                    break;
                case 1:
                    drawRectangle(image, item);
                    break;
                case 2:
                    drawCircle(image,item);
                    break;
                default:
                    break;
            }
        }
        ImageIO.write(image, "png", response.getOutputStream());
    }

    private void drawText(BufferedImage image, DrawImageCriteria.Item item) {
        String text = item.getText();
        if (!StringUtils.hasText(text)) {
            return;
        }
        Integer x = item.getX();
        Integer y = item.getY();
        CommonTextBlock textBlock = CommonTextBlock.commonTextBlockBuilder()
                .type(BlockType.TEXT).x(x).y(y)
                .textColor(TextColor.getInstance(item.getColor()))
                .area(TextArea.HORIZONTAL)
                .font(item.getFontName())
                .fontSize(item.getFontSize())
                .text(text).build();
        try {
            textBlockDrawer.draw(image, textBlock);
        } catch (Exception e) {
            log.error("Image process error", e);
        }
    }

    private void drawRectangle(BufferedImage image, DrawImageCriteria.Item item) {
        RectangleBlock rectangleBlock = RectangleBlock.rectangleBlockBuilder()
                .type(BlockType.RECTANGLE)
                .x(item.getX())
                .y(item.getY())
                .width(item.getW())
                .height(item.getH())
                .color(item.getColor())
                .fillColor(item.getFillColor())
                .borderWidth(item.getBorder())
                .build();
        rectangleBlockDrawer.draw(image, rectangleBlock);
    }

    private void drawCircle(BufferedImage image, DrawImageCriteria.Item item) {
        CircleBlock circleBlock = CircleBlock.circleBlockBuilder()
                .type(BlockType.RECTANGLE)
                .x(item.getX())
                .y(item.getY())
                .radius(item.getRadius())
                .color(item.getColor())
                .fillColor(item.getFillColor())
                .borderWidth(item.getBorder())
                .build();
        circleBlockDrawer.draw(image, circleBlock);
    }
}
