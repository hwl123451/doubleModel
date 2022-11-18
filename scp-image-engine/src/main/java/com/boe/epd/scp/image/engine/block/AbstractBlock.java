package com.boe.epd.scp.image.engine.block;

import lombok.Setter;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public abstract class AbstractBlock implements Block {

    protected BlockType type;
    protected Integer x;
    protected Integer y;

    public AbstractBlock(BlockType type, Integer x, Integer y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }

    @Override
    public BlockType getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = BlockType.getInstance(type);
    }

    @Override
    public Integer getX() {
        return x;
    }

    @Override
    public Integer getY() {
        return y;
    }
}
