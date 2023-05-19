package com.boe.epd.scp.image.engine.draw;

import com.boe.epd.scp.image.engine.ImageEngineException;
import com.boe.epd.scp.image.engine.block.TableBlock;
import com.boe.epd.scp.image.engine.block.TextArea;
import com.boe.epd.scp.image.engine.util.FontsLoader;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class TableBlockDrawer implements BlockDrawer<TableBlock> {

    private static final Color[] COLORS = {Color.WHITE, Color.BLACK, Color.RED, Color.YELLOW};
    private static final Integer DEFAULT_TEXT_PADDING = 18;
    @Resource
    private FontsLoader fontsLoader;

    @Override
    public void draw(BufferedImage image, TableBlock block) throws ImageEngineException {
        try {
            List<TableBlock.TableColumnBlock> tableColumnBlocks = block.getColumns();
            if (CollectionUtils.isEmpty(tableColumnBlocks)) {
                log.warn("Drawing text block stopped : table column blocks must not be empty");
                return;
            }
            ColumnMeasure[] columnMeasures = assignColumnsWidth(image, block);
            int index = 0;
            for (TableBlock.TableColumnBlock tableColumnBlock : tableColumnBlocks) {
                TableBlock.TableColumnBlock.TableColumnBodyBlock bodyBlock = tableColumnBlock.getBody();
                List<String> cellsTexts = bodyBlock.getCellsTexts();
                if (CollectionUtils.isEmpty(cellsTexts)) {
                    continue;
                }
                ColumnMeasure columnMeasure = columnMeasures[index++];
                drawHeadBlock(image, columnMeasure, tableColumnBlock.getHead());
                drawBodyBlock(image, columnMeasure, bodyBlock);
            }
        } catch (Exception ex) {
            log.error("Draw table block error", ex);
            throw new ImageEngineException(ex);
        }
    }

    private void drawHeadBlock(BufferedImage image, ColumnMeasure columnMeasure,
                               TableBlock.TableColumnBlock.TableColumnHeadBlock block) {
        if (block == null) {
            return;
        }
        Graphics graphics = image.getGraphics();
        String text = block.getText();
        String fontName = block.getFont();
        int fontSize = block.getFontSize();
        TextArea area = block.getArea();
        Integer intColor = block.getTextColor().getColor();
        Color color = intColor < 0 ? new Color(intColor) : COLORS[intColor];
        int x = columnMeasure.getX();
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
        String[] mTexts = text.split("\\n|\\r\\n");
        int ml = mTexts.length;
        for (int k = 0; k < ml; k++) {
            String mText = mTexts[k];
            int mTextWidth = fontMetrics.stringWidth(mText);
            switch (area) {
                case HORIZONTAL_RIGHT:
                    x = columnMeasure.getX() + Math.max(columnMeasure.getWidth() - mTextWidth, 0);
                    break;
                case HORIZONTAL_CENTER:
                    x = columnMeasure.getX() + Math.max((columnMeasure.getWidth() - mTextWidth) / 2, 0);
                    break;
                case HORIZONTAL_LEFT:
                case HORIZONTAL:
                default:
                    break;
            }
            if (font.canDisplayUpTo(mText) == -1) {
                graphics.drawString(mText, x, (y + ascent) + k * fontSize);
            } else {
                drawTextWidthDefaultFont(graphics, font, mText, style, fontSize, x, (y + ascent) + k * fontSize);
            }
        }
    }

    private void drawBodyBlock(BufferedImage image, ColumnMeasure columnMeasure,
                               TableBlock.TableColumnBlock.TableColumnBodyBlock block) {
        Graphics graphics = image.getGraphics();
        List<String> cellsTexts = block.getCellsTexts();
        String fontName = block.getFont();
        int fontSize = block.getFontSize();
        TextArea area = block.getArea();
        Integer intColor = block.getTextColor().getColor();
        Color color = intColor < 0 ? new Color(intColor) : COLORS[intColor];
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
        int x = columnMeasure.getX();
        for (int i = 0; i < cellsTexts.size(); i++) {
            String text = cellsTexts.get(i);
            int y = block.getCellsTextY().get(i);
            String[] mTexts = text.split("\\n|\\r\\n");
            int ml = mTexts.length;
            for (int k = 0; k < ml; k++) {
                String mText = mTexts[k];
                int mTextWidth = fontMetrics.stringWidth(mText);
                switch (area) {
                    case HORIZONTAL_RIGHT:
                        x = columnMeasure.getX() + Math.max(columnMeasure.getWidth() - mTextWidth, 0);
                        break;
                    case HORIZONTAL_CENTER:
                        x = columnMeasure.getX() + Math.max((columnMeasure.getWidth() - mTextWidth) / 2, 0);
                        break;
                    case HORIZONTAL_LEFT:
                    case HORIZONTAL:
                    default:
                        break;
                }
                String finalText = mTextWidth > columnMeasure.getWidth() ?
                        mText.substring(0, columnMeasure.getWidth() / fontSize - 1) + "..." : mText;
                if (font.canDisplayUpTo(finalText) == -1) {
                    graphics.drawString(finalText, x, (y + ascent) + k * fontSize);
                } else {
                    drawTextWidthDefaultFont(graphics, font, finalText, style, fontSize, x, (y + ascent) + k * fontSize);
                }
            }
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

    private ColumnMeasure[] assignColumnsWidth(BufferedImage image, TableBlock tableBlock) {
        Graphics graphics = image.getGraphics();
        List<TableBlock.TableColumnBlock> tableColumnBlocks = tableBlock.getColumns();
        ColumnMeasure[] columnMeasures = new ColumnMeasure[tableColumnBlocks.size()];
        int columnMaxTextWidthCount = 0;
        List<Integer> columnMaxTextWidths = new ArrayList<>(tableColumnBlocks.size());
        int defaultColumnWidth = tableBlock.getW() / tableColumnBlocks.size();
        boolean columnMaxTextOutOfBounds = false;
        for (TableBlock.TableColumnBlock tableColumnBlock : tableColumnBlocks) {
            TableBlock.TableColumnBlock.TableColumnBodyBlock bodyBlock = tableColumnBlock.getBody();
            Font font = fontsLoader.getFont(bodyBlock.getFont(), bodyBlock.getFontSize());
            graphics.setFont(font);
            FontMetrics fontMetrics = graphics.getFontMetrics(font);
            List<String> texts = bodyBlock.getCellsTexts();
            int maxTextWidth = 0;
            for (String text : texts) {
                int textWidth = fontMetrics.stringWidth(text);
                maxTextWidth = Math.max(textWidth, maxTextWidth);
            }
            columnMaxTextWidths.add(maxTextWidth);
            columnMaxTextWidthCount += maxTextWidth;
            if (!columnMaxTextOutOfBounds) {
                columnMaxTextOutOfBounds = maxTextWidth > defaultColumnWidth;
            }
        }
        if (!columnMaxTextOutOfBounds) {
            for (TableBlock.TableColumnBlock tableColumnBlock : tableColumnBlocks) {
                int i = tableColumnBlock.getIndex() - 1;
                int columnX = tableBlock.getX() + i * defaultColumnWidth;
                ColumnMeasure columnMeasure = ColumnMeasure.builder().x(columnX).width(defaultColumnWidth).build();
                columnMeasures[i] = columnMeasure;
            }
            return columnMeasures;
        }
        List<Integer> columnMaxWidths = new ArrayList<>(columnMaxTextWidths.size());
        int maxColumnWidth = 0;
        int maxColumnIndex = 0;
        for (int i = 0; i < columnMaxTextWidths.size(); i++) {
            int columnMaxWidth = tableBlock.getW() * columnMaxTextWidths.get(i) / columnMaxTextWidthCount;
            maxColumnWidth = Math.max(columnMaxWidth, maxColumnWidth);
            maxColumnIndex = maxColumnWidth == columnMaxWidth ? i : maxColumnIndex;
            columnMaxWidths.add(columnMaxWidth);
        }
        int gap;
        for (int i = 0; i < columnMaxTextWidths.size(); i++) {
            if ((gap = columnMaxTextWidths.get(i) - columnMaxWidths.get(i)) > 0
                    && i != maxColumnIndex) {
                columnMaxWidths.set(i, columnMaxTextWidths.get(i) + DEFAULT_TEXT_PADDING);
                maxColumnWidth = columnMaxWidths.get(maxColumnIndex);
                columnMaxWidths.set(maxColumnIndex, maxColumnWidth - gap - DEFAULT_TEXT_PADDING);
            }
        }
        int columnX = tableBlock.getX();
        for (int i = 0; i < columnMaxWidths.size(); i++) {
            ColumnMeasure columnMeasure = ColumnMeasure.builder().x(columnX).width(columnMaxWidths.get(i)).build();
            columnMeasures[i] = columnMeasure;
            columnX += columnMaxWidths.get(i);
        }
        return columnMeasures;
    }

    @Builder
    @Getter
    private static class ColumnMeasure {
        private int x;
        private int width;
    }
}
