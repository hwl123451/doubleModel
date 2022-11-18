package com.boe.epd.scp.image.engine.block;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicSource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
public class BlockParser {

    private static final String EMPTY_BG_NAME = "";

    public List<Block> parseFromBlockJson(String blockJsStr) throws Exception {
        return parseFromBlockJson(blockJsStr, EMPTY_BG_NAME);
    }

    public List<Block> parseFromBlockJson(String blockJsStr, String bgImgName) {
        List<Block> blocks = new ArrayList<>();
        if (StringUtils.isNotEmpty(blockJsStr)) {
            JSONArray blocksJsAry = JSONObject.parseArray(blockJsStr);
            if (CollectionUtils.isNotEmpty(blocksJsAry)) {
                for (Object blockObj : blocksJsAry) {
                    JSONObject blockJsObj = (JSONObject) blockObj;
                    Integer type = blockJsObj.getInteger("type");
                    Integer x = blockJsObj.getInteger("x");
                    Integer y = blockJsObj.getInteger("y");
                    switch (type) {
                        case 0:
                            CommonTextBlock textBlock = CommonTextBlock.commonTextBlockBuilder()
                                    .type(BlockType.getInstance(type)).x(x).y(y)
                                    .textColor(TextColor.getInstance(blockJsObj.getInteger("textColor")))
                                    .area(TextArea.getInstance(blockJsObj.getInteger("area")))
                                    .font(blockJsObj.getString("font"))
                                    .fontSize(blockJsObj.getInteger("fontSize"))
                                    .text(blockJsObj.getString("text")).build();
                            blocks.add(textBlock);
                            break;
                        case 1:
                            String previewImgName = blockJsObj.getString("previewImage");
                            BufferedImageBlock previewBlock = BufferedImageBlock.bufferedImageBlockBuilder()
                                    .type(BlockType.getInstance(type)).x(0).y(0)
                                    .path(previewImgName)
                                    .height(0).width(0).build();
                            blocks.add(previewBlock);
                            break;
                        case 2:
                            String logoImgName = blockJsObj.getString("url");
                            BufferedImageBlock logoBlock = BufferedImageBlock.bufferedImageBlockBuilder()
                                    .type(BlockType.getInstance(type)).x(x).y(y)
                                    .path(logoImgName)
                                    .height(blockJsObj.getInteger("h"))
                                    .width(blockJsObj.getInteger("w")).build();
                            blocks.add(logoBlock);
                            break;
                        case 3:
                            TableBlock tableBlock = JSONObject.parseObject(blockJsObj.toJSONString(),
                                    TableBlock.class);
                            blocks.add(tableBlock);
                            break;
                        case 4:
                            DynamicTextBlock dynamicTextBlock = DynamicTextBlock.dynamicTextBlockBuilder()
                                    .type(BlockType.getInstance(type)).x(x).y(y)
                                    .textColor(TextColor.getInstance(blockJsObj.getInteger("textColor")))
                                    .area(TextArea.getInstance(blockJsObj.getInteger("area")))
                                    .font(blockJsObj.getString("font"))
                                    .fontSize(blockJsObj.getInteger("fontSize"))
                                    .text(blockJsObj.getString("text"))
                                    .source(DynamicSource.getInstance(blockJsObj.getString("source")))
                                    .build();
                            blocks.add(dynamicTextBlock);
                            break;
                        case 5:
                            Integer subType = blockJsObj.getInteger("subType");
                            switch (DynamicImageBlockSubType.getInstance(subType)) {
                                case CONFERENCE_ROOM_QRCODE:
                                    QrCodeImageBlock qrCodeBlock = QrCodeImageBlock.qrCodeImageBlockBuilder()
                                            .type(BlockType.getInstance(type)).x(x).y(y)
                                            .subType(DynamicImageBlockSubType.CONFERENCE_ROOM_QRCODE)
                                            .height(blockJsObj.getInteger("h"))
                                            .width(blockJsObj.getInteger("w"))
                                            .content(blockJsObj.getString("source"))
                                            .build();
                                    blocks.add(qrCodeBlock);
                                    break;
                                case DOORPLATE_BATTERY:
                                    DynamicImageBlock dynamicImageBlock = DynamicImageBlock.dynamicImageBlockBuilder()
                                            .type(BlockType.getInstance(type)).x(x).y(y)
                                            .subType(DynamicImageBlockSubType.DOORPLATE_BATTERY)
                                            .height(blockJsObj.getInteger("h"))
                                            .width(blockJsObj.getInteger("w"))
                                            .source(DynamicSource.getInstance(blockJsObj.getString("source")))
                                            .build();
                                    blocks.add(dynamicImageBlock);
                                    break;
                                default:
                            }
                            break;
                        default:
                    }
                }
            }
        }
        BufferedImageBlock bgBlock = BufferedImageBlock.bufferedImageBlockBuilder()
                .type(BlockType.BACKGROUND).path(bgImgName == null ? EMPTY_BG_NAME : bgImgName).build();
        blocks.add(bgBlock);
        return blocks;
    }
}
