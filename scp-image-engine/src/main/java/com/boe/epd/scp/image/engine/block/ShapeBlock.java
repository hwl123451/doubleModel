package com.boe.epd.scp.image.engine.block;

/**
 * @author 10064858
 * @date 2024/2/21 10:26
 */
public interface ShapeBlock extends Block{
    Integer getColor();

    Integer getFillColor();

    Integer getBorderWidth();
}
