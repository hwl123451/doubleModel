package com.boe.epd.scp.image.engine.block;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicSource;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Setter
@Getter
public class DynamicTextBlock extends CommonTextBlock {

    private DynamicSource source;

    @JSONCreator
    public DynamicTextBlock(Integer x, Integer y,
                            TextArea area, Integer fontSize, String font, TextColor textColor, String text) {
        super(BlockType.DYNAMIC_TEXT, x, y, area, fontSize, font, textColor, text);
    }


    @Builder(builderMethodName = "dynamicTextBlockBuilder")
    public DynamicTextBlock(BlockType type, Integer x, Integer y,
                            TextArea area, Integer fontSize, String font, TextColor textColor, String text,
                            DynamicSource source) {
        super(type, x, y, area, fontSize, font, textColor, text);
        this.source = source;
    }

    public void setSource(String source) {
        this.source = DynamicSource.getInstance(source);
    }

}
