package com.boe.epd.scp.image.engine.block;

import lombok.Builder;
import lombok.Setter;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Setter
public class CommonTextBlock extends AbstractBlock implements TextBlock {

    protected TextArea area;
    protected Integer fontSize;
    protected String font;
    protected TextColor textColor;
    protected String text;

    @Builder(builderMethodName = "commonTextBlockBuilder")
    public CommonTextBlock(BlockType type, Integer x, Integer y,
                           TextArea area, Integer fontSize, String font, TextColor textColor, String text) {
        super(type, x, y);
        this.area = area;
        this.fontSize = fontSize;
        this.font = font;
        this.textColor = textColor;
        this.text = text;
    }

    @Override
    public TextArea getArea() {
        return area;
    }

    public void setArea(Integer area) {
        this.area = TextArea.getInstance(area);
    }

    @Override
    public Integer getFontSize() {
        return fontSize;
    }

    @Override
    public String getFont() {
        return font;
    }

    @Override
    public TextColor getTextColor() {
        return textColor;
    }

    @Override
    public String getText() {
        return text;
    }
}
