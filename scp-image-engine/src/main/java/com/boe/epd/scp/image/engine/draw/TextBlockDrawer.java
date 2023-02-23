package com.boe.epd.scp.image.engine.draw;

import com.boe.epd.scp.image.engine.ImageEngineException;
import com.boe.epd.scp.image.engine.block.TextArea;
import com.boe.epd.scp.image.engine.block.TextBlock;
import com.boe.epd.scp.image.engine.util.FontsLoader;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class TextBlockDrawer implements BlockDrawer<TextBlock> {

    private static final Color[] COLORS = {Color.WHITE, Color.BLACK, Color.RED, Color.YELLOW};
    @Resource
    private FontsLoader fontsLoader;

    @Override
    public void draw(BufferedImage image, TextBlock block) throws ImageEngineException {
        try {
            Graphics graphics = image.getGraphics();
            int height = image.getHeight();
            int width = image.getWidth();
            String text = block.getText();
            if (StringUtils.isEmpty(text)) {
                log.warn("Drawing text block stopped : text is empty");
                return;
            }
            String fontName = block.getFont();
            int fontSize = block.getFontSize();
            TextArea area = block.getArea();
            Integer intColor = block.getTextColor().getColor();
            Color color = intColor < 0 ? new Color(intColor) : COLORS[intColor];
            int x = block.getX();
            int y = block.getY();
            Font font = fontsLoader.getFont(fontName, fontSize);
            graphics.setColor(color);
            graphics.setFont(font);
            FontMetrics fontMetrics = graphics.getFontMetrics(font);
            int ascent = fontMetrics.getAscent();
            int descent = fontMetrics.getDescent();
            int textHeight = fontMetrics.getHeight();
            if (area == TextArea.VERTICAL) {
                String[] mTexts = text.split("\\n|\\r\\n");
                int ml = mTexts.length;
                for (int k = 0; k < ml; k++) {
                    String mText = mTexts[k];
                    int length = mText.length();
                    int mTextHeight = fontSize * length + descent;
                    if (mTextHeight > height - y) {
                        BufferedImage textImage = new BufferedImage(fontSize, mTextHeight, 3);
                        Graphics textGraphics = textImage.getGraphics();
                        textGraphics.setFont(font);
                        textGraphics.setColor(color);
                        for (int i = 0; i < length; i++) {
                            String s = String.valueOf(mText.charAt(i));
                            int sWidth = fontMetrics.charWidth(mText.charAt(i));
                            int dx = (fontSize - sWidth) / 2;
                            textGraphics.drawString(s, dx, ascent + fontSize * i);
                        }
                        textGraphics.dispose();
                        graphics.drawImage(textImage, x + k * fontSize, y, fontSize, (height - y), null);
                    } else {
                        for (int i = 0; i < length; i++) {
                            String s = String.valueOf(mText.charAt(i));
                            int sWidth = fontMetrics.charWidth(mText.charAt(i));
                            int dx = (fontSize - sWidth) / 2;
                            graphics.drawString(s, x + dx + k * fontSize, y + ascent + fontSize * i);
                        }
                    }
                }
            } else {
                String[] mTexts = text.split("\\n|\\r\\n");
                int ml = mTexts.length;
                for (int k = 0; k < ml; k++) {
                    String mText = mTexts[k];
                    int mTextWidth = fontMetrics.stringWidth(mText);
                    switch (area) {
                        case HORIZONTAL_LEFT:
                            x = 0;
                            break;
                        case HORIZONTAL_RIGHT:
                            x = Math.max(width - mTextWidth, 0);
                            break;
                        case HORIZONTAL_CENTER:
                            x = Math.max((width - mTextWidth) / 2, 0);
                            break;
                        case HORIZONTAL:
                        default:
                            break;
                    }
                    if (x + mTextWidth > width) {
                        BufferedImage textImage = new BufferedImage(mTextWidth, textHeight, 3);
                        Graphics textGraphics = textImage.getGraphics();
                        textGraphics.setFont(font);
                        textGraphics.setColor(color);
                        textGraphics.drawString(mText, 0, ascent);
                        textGraphics.dispose();
                        graphics.drawImage(textImage, x, y + k * fontSize, (width - x), textHeight, null);
                    } else {
                        graphics.drawString(mText, x, (y + ascent) + k * fontSize);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Draw text block error", ex);
            throw new ImageEngineException(ex);
        }
    }
}