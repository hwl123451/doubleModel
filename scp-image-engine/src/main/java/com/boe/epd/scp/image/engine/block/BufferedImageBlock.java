package com.boe.epd.scp.image.engine.block;

import lombok.Builder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class BufferedImageBlock extends CommonImageBlock {
    @Builder(builderMethodName = "bufferedImageBlockBuilder")
    public BufferedImageBlock(BlockType type, Integer x, Integer y,
                              Integer height, Integer width, String path) {
        super(type, x, y, height, width, path);
    }

    public BufferedImage getBufferedImage() {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
