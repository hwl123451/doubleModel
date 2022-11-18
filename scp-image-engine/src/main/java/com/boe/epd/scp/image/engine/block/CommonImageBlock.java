package com.boe.epd.scp.image.engine.block;

import lombok.Builder;
import lombok.Setter;

import java.io.File;
import java.net.URI;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Setter
public class CommonImageBlock extends AbstractBlock implements ImageBlock {
    protected Integer height;
    protected Integer width;
    protected String path;

    @Builder(builderMethodName = "commonImageBlockBuilder")
    public CommonImageBlock(BlockType type, Integer x, Integer y,
                            Integer height, Integer width, String path) {
        super(type, x, y);
        this.height = height;
        this.width = width;
        this.path = path;
    }

    @Override
    public Integer getHeight() {
        return height;
    }

    @Override
    public Integer getWidth() {
        return width;
    }

    @Override
    public String getPath() {
        return path;
    }

}
