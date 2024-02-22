package com.boe.epd.scp.image.engine.block;

import lombok.Builder;

/**
 * @author 10064858
 * @date 2024/2/21 10:32
 */
public class RectangleBlock extends AbstractBlock implements ShapeBlock {
    private final Integer color;
    private final Integer fillColor;
    private final Integer borderWidth;
    private final Integer width;
    private final Integer height;

    @Builder(builderMethodName = "rectangleBlockBuilder")
    public RectangleBlock(BlockType type, Integer x, Integer y, Integer color, Integer fillColor, Integer borderWidth,
                          Integer width, Integer height) {
        super(type, x, y);
        this.color = color;
        this.fillColor = fillColor;
        this.borderWidth = borderWidth;
        this.width = width;
        this.height = height;
    }
    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    @Override
    public Integer getColor() {
        return color;
    }

    @Override
    public Integer getFillColor() {
        return fillColor;
    }

    @Override
    public Integer getBorderWidth() {
        return borderWidth;
    }
}
