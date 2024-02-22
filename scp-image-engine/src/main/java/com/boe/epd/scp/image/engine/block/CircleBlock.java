package com.boe.epd.scp.image.engine.block;

import lombok.Builder;

/**
 * @author 10064858
 * @date 2024/2/21 10:32
 */
public class CircleBlock extends AbstractBlock implements ShapeBlock {
    private final Integer color;
    private final Integer fillColor;
    private final Integer borderWidth;
    private final Integer radius;
    @Builder(builderMethodName = "circleBlockBuilder")
    public CircleBlock(BlockType type, Integer x, Integer y, Integer color, Integer fillColor, Integer borderWidth, Integer radius) {
        super(type, x, y);
        this.color = color;
        this.fillColor = fillColor;
        this.borderWidth = borderWidth;
        this.radius = radius;
    }

    public Integer getRadius() {
        return radius;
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
