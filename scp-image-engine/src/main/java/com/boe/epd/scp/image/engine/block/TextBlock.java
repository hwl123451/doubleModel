package com.boe.epd.scp.image.engine.block;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface TextBlock extends Block {
    TextArea getArea();

    Integer getFontSize();

    String getFont();

    TextColor getTextColor();

    String getText();
}
