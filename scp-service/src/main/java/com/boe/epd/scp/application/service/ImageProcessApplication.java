package com.boe.epd.scp.application.service;

import ai.onnxruntime.OrtException;
import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.criteria.DrawImageCriteria;
import com.boe.epd.scp.application.criteria.OptimizeImageCriteria;
import com.boe.epd.scp.image.engine.ImageEngine;
import com.boe.epd.scp.image.engine.block.TextArea;
import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.image.engine.draw.CircleBlockDrawer;
import com.boe.epd.scp.image.engine.draw.RectangleBlockDrawer;
import com.boe.epd.scp.image.engine.draw.TextBlockDrawer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Base64;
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
    @Autowired
    ImageEngine imageEngine;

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
                    drawCircle(image, item);
                    break;
                case 3:
                    drawImage(image, item);
                    break;
                default:
                    break;
            }
        }
        ImageIO.write(image, "png", response.getOutputStream());
    }

    public void optimizeImage(OptimizeImageCriteria criteria, HttpServletResponse response) {
        String image = criteria.getImage();
        String colorValue = JSON.toJSONString(criteria.getColors());
        BufferedImage src;
        try {
            if (image.startsWith("http")) {
                src = ImageIO.read(new URL(image));
            } else {
                byte[] decode = Base64.getDecoder().decode(image);
                ByteArrayInputStream inputStream = new ByteArrayInputStream(decode);
                src = ImageIO.read(inputStream);
                inputStream.close();
            }
            if (src != null) {
//                BufferedImage dst = imageEngine.optimizeImage(src, colorValue);
                ImageIO.write(src, "png", response.getOutputStream());
            }
        } catch (IOException e) {
            log.error("optimize image error:", e);
        }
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
                .area(TextArea.getInstance(item.getArea()))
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


    private void drawImage(BufferedImage image, DrawImageCriteria.Item item) {
        try {
            BufferedImage icon;
            if (item.getImage().startsWith("http")) {
                icon = ImageIO.read(new URL(item.getImage()));
            } else {
                byte[] decoded = Base64.getDecoder().decode(item.getImage());
                ByteArrayInputStream inputStream = new ByteArrayInputStream(decoded);
                icon = ImageIO.read(inputStream);
                inputStream.close();
            }
            Graphics graphics = image.getGraphics();
            if (ObjectUtils.isEmpty(item.getW()) || ObjectUtils.isEmpty(item.getH())) {
                graphics.drawImage(icon, item.getX(), item.getY(), null);
            } else {
                graphics.drawImage(icon, item.getX(), item.getY(), item.getH(), item.getW(), null);
            }
            graphics.dispose();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
