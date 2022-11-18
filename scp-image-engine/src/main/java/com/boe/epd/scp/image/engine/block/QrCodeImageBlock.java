package com.boe.epd.scp.image.engine.block;

import com.boe.epd.scp.image.engine.block.dynamic.DynamicSource;
import com.boe.epd.scp.image.engine.util.QrCodeGenerator;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.awt.image.BufferedImage;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class QrCodeImageBlock extends DynamicImageBlock {
    @Setter
    @Getter
    private String content;

    @Builder(builderMethodName = "qrCodeImageBlockBuilder")
    public QrCodeImageBlock(BlockType type, Integer x, Integer y,
                            Integer height, Integer width, String path,
                            DynamicImageBlockSubType subType, DynamicSource source,
                            String content) {
        super(type, x, y, height, width, path, subType, source);
        this.content = content;
    }

    @Override
    public BufferedImage getBufferedImage() {
        try {
            return QrCodeGenerator.generate(content, width, height);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
