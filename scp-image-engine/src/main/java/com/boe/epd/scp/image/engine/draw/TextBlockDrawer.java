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
        if (image == null) {
            throw new ImageEngineException("BG-image can not be null");
        }
        Graphics graphics = image.getGraphics();
        try {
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
            int style;
            if (fontName.contains("-B")) {
                style = Font.BOLD;
            } else if (fontName.contains("-I")) {
                style = Font.ITALIC;
            } else {
                style = Font.PLAIN;
            }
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
                            char c = mText.charAt(i);
                            String s = String.valueOf(c);
                            int sWidth = fontMetrics.charWidth(c);
                            int dx = (fontSize - sWidth) / 2;
                            if (!font.canDisplay(c)) {
                                textGraphics.setFont(new Font(null, style, fontSize));
                                textGraphics.drawString(s, dx, ascent + fontSize * i);
                                textGraphics.setFont(font);
                            } else {
                                textGraphics.drawString(s, dx, ascent + fontSize * i);
                            }
                        }
                        textGraphics.dispose();
                        graphics.drawImage(textImage, x + k * fontSize, y, fontSize, (height - y), null);
                    } else {
                        for (int i = 0; i < length; i++) {
                            char c = mText.charAt(i);
                            String s = String.valueOf(c);
                            int sWidth = fontMetrics.charWidth(c);
                            int dx = (fontSize - sWidth) / 2;
                            if (!font.canDisplay(c)) {
                                graphics.setFont(new Font(null, style, fontSize));
                                graphics.drawString(s, x + dx + k * fontSize, y + ascent + fontSize * i);
                                graphics.setFont(font);
                            } else {
                                graphics.drawString(s, x + dx + k * fontSize, y + ascent + fontSize * i);
                            }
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
                        if (font.canDisplayUpTo(mText) == -1) {
                            textGraphics.drawString(mText, 0, ascent);
                        } else {
                            drawTextWidthDefaultFont(textGraphics, font, mText, style, fontSize, 0, ascent);
                        }
                        textGraphics.dispose();
                        graphics.drawImage(textImage, x, y + k * fontSize, (width - x), textHeight, null);
                    } else {
                        if (font.canDisplayUpTo(mText) == -1) {
                            graphics.drawString(mText, x, (y + ascent) + k * fontSize);
                        } else {
                            drawTextWidthDefaultFont(graphics, font, mText, style, fontSize, x, (y + ascent) + k * fontSize);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Draw text block error", ex);
            throw new ImageEngineException(ex);
        }
    }

    private void drawTextWidthDefaultFont(Graphics graphics, Font font, String text, int style, int size, int x, int y) {
        FontMetrics fontMetrics = graphics.getFontMetrics(font);
        graphics.drawString(text, x, y);
        int length = text.length();
        Font defaultFont = new Font(null, style, size);
        graphics.setFont(defaultFont);
        for (int i = 0; i < length; i++) {
            char c = text.charAt(i);
            if (!font.canDisplay(c)) {
                String substring = text.substring(0, i);
                int x1 = fontMetrics.stringWidth(substring) + x;
                graphics.drawString(String.valueOf(c), x1, y);
            }
        }
        graphics.setFont(font);
    }
}