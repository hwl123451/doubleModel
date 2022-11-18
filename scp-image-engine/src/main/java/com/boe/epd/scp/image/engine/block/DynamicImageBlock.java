package com.boe.epd.scp.image.engine.block;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicSource;
import com.boe.epd.scp.image.engine.util.QrCodeGenerator;
import lombok.Builder;
import lombok.Getter;

import java.awt.image.BufferedImage;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Getter
public class DynamicImageBlock extends BufferedImageBlock {

    protected DynamicSource source;
    protected DynamicImageBlockSubType subType;

    @JSONCreator
    public DynamicImageBlock(Integer x, Integer y,
                             Integer height, Integer width, String path) {
        super(BlockType.DYNAMIC_IMAGE, x, y, height, width, path);
    }

    @Builder(builderMethodName = "dynamicImageBlockBuilder")
    public DynamicImageBlock(BlockType type, Integer x, Integer y,
                             Integer height, Integer width, String path,
                             DynamicImageBlockSubType subType, DynamicSource source) {
        super(type, x, y, height, width, path);
        this.subType = subType;
        this.source = source;
    }

}
