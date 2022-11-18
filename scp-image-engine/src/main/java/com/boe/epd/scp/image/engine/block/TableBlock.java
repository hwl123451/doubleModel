package com.boe.epd.scp.image.engine.block;

import com.alibaba.fastjson.annotation.JSONCreator;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicSource;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Getter
@Setter
public class TableBlock extends AbstractBlock {
    private Integer w;
    private Integer h;
    private Integer rowDisplayLimits;
    private List<TableColumnBlock> columns;

    @JSONCreator
    public TableBlock(Integer x, Integer y) {
        super(BlockType.TABLE, x, y);
    }

    @Builder(builderMethodName = "tableBlockBuilder")
    public TableBlock(BlockType type, Integer x, Integer y,
                      Integer w, Integer h, Integer rowDisplayLimits,
                      List<TableColumnBlock> columns) {
        super(type, x, y);
        this.w = w;
        this.h = h;
        this.rowDisplayLimits = rowDisplayLimits;
        this.columns = columns;
    }

    @Getter
    @Setter
    public static class TableColumnBlock extends AbstractBlock {
        private Integer index;
        private DynamicSource source;
        private TableColumnHeadBlock head;
        private TableColumnBodyBlock body;

        @JSONCreator
        public TableColumnBlock(Integer x, Integer y, Integer index) {
            super(BlockType.TABLE, x, y);
            this.index = index;
        }

        @Builder(builderMethodName = "tableColumnBlockBuilder")
        public TableColumnBlock(BlockType type, Integer x, Integer y,
                                Integer index, DynamicSource source,
                                TableColumnHeadBlock head, TableColumnBodyBlock body) {
            super(type, x, y);
            this.index = index;
            this.source = source;
            this.head = head;
            this.body = body;
        }

        public void setSource(String source) {
            this.source = DynamicSource.getInstance(source);
        }

        @Getter
        @Setter
        public static class TableColumnHeadBlock extends CommonTextBlock {

            @Builder(builderMethodName = "tableColumnHeadBlock")
            public TableColumnHeadBlock(BlockType type, Integer x, Integer y,
                                        TextArea area, Integer fontSize, String font, TextColor textColor, String text) {
                super(type, x, y, area, fontSize, font, textColor, text);
            }
        }

        @Getter
        @Setter
        public static class TableColumnBodyBlock extends CommonTextBlock {
            private List<Integer> cellsTextY;
            private List<String> cellsTexts;
            private String textPrefix;

            @Builder(builderMethodName = "tableColumnBodyBlock")
            public TableColumnBodyBlock(BlockType type, Integer x, Integer y,
                                        TextArea area, Integer fontSize, String font, TextColor textColor,
                                        String text, String textPrefix, List<Integer> cellsTextY) {
                super(type, x, y, area, fontSize, font, textColor, text);
                this.textPrefix = textPrefix;
                this.cellsTextY = cellsTextY;
                this.cellsTexts = new ArrayList<>(cellsTextY.size());
            }

            public void addCellText(Integer index, String text) {
                this.cellsTexts.add(index, text);
            }
        }

    }
}
