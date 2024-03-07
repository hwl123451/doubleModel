package com.boe.epd.scp.image.engine;

import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.image.engine.block.dynamic.DoorplateDynamicSource;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicImageHandler;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicSource;
import com.boe.epd.scp.image.engine.block.dynamic.DynamicTextHandler;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class ConferenceRoomDoorplateImageGenerator extends StandardImageGenerator {

    @Value("${application.template-share-bg-path}")
    private String templateShareBgPath;

    /**
     * generate bin file from template, blocks and conference data
     *
     * @param templateSize         template size
     * @param templateBlocks       template blocks, json format
     * @param templateOwner        user id of template
     * @param doorplateEntity      doorplate entity, bluetooth or wifi
     * @param conferenceRoomEntity conference room entity
     * @param conferenceEntities   future conference entities
     * @param nextConference       next conference entity
     * @param bgImgName            background image file name
     * @param imgPath              target bin file path
     * @param <T>                  doorplate entity, bluetooth or wifi
     * @return wether to generate
     */
    public <T> boolean generate(Integer templateSize, String templateBlocks, String templateOwner,
                                T doorplateEntity, ConferenceRoomEntity conferenceRoomEntity,
                                List<ConferenceEntity> conferenceEntities, ConferenceEntity nextConference,
                                String bgImgName, String imgPath, TemplateTypeBo templateTypeBo) {
        try {
            if (doorplateEntity == null) {
                log.warn("Doorplate must not be null");
                return false;
            }
            if (templateSize == null) {
                throw new IllegalArgumentException("Template size must not be null");
            }
            if (StringUtils.isEmpty(bgImgName)) {
                throw new IllegalArgumentException("Background image name must not be null");
            }
            if (StringUtils.isEmpty(templateBlocks)) {
                throw new IllegalArgumentException("Template blocks must not be null");
            }
            if (conferenceRoomEntity == null) {
                throw new IllegalArgumentException("Conference room must not be null");
            }
            if (StringUtils.isEmpty(imgPath)) {
                throw new IllegalArgumentException("Image path must not be null");
            }
            //parse blocks
            List<Block> blocks = blockParser.parseFromBlockJson(templateBlocks, bgImgName);
            return generate(templateSize, templateOwner,
                    blocks, doorplateEntity, conferenceRoomEntity, conferenceEntities, nextConference,
                    new File(imgPath), templateTypeBo);
        } catch (Exception ex) {
            log.error("Generate conference room doorplate image error", ex);
        }
        return false;
    }

    /**
     * generate bin file from template, blocks and conference data
     *
     * @param templateSize         template size
     * @param templateOwner        user id of template
     * @param blocks               template blocks
     * @param doorplateEntity      doorplate entity, bluetooth or wifi
     * @param conferenceRoomEntity conference room entity
     * @param conferenceEntities   future conference entities
     * @param nextConference       next conference entity
     * @param binFile              target bin file
     * @param <T>                  doorplate entity, bluetooth or wifi
     * @return wether to generate
     */
    public <T> boolean generate(Integer templateSize, String templateOwner, List<Block> blocks,
                                T doorplateEntity, ConferenceRoomEntity conferenceRoomEntity,
                                List<ConferenceEntity> conferenceEntities, ConferenceEntity nextConference,
                                File binFile, TemplateTypeBo templateTypeBo) {
        try {
            if (doorplateEntity == null) {
                log.warn("Doorplate must not be null");
                return false;
            }
            if (templateSize == null) {
                throw new IllegalArgumentException("Template size must not be null");
            }
            if (CollectionUtils.isEmpty(blocks)) {
                throw new IllegalArgumentException("Blocks must not be null");
            }
            if (conferenceRoomEntity == null) {
                throw new IllegalArgumentException("Conference room must not be null");
            }
            if (binFile == null) {
                throw new IllegalArgumentException("Bin file must not be null");
            }
            List<Block> subBlocks = new ArrayList<>();
            String bgPath = MessageFormat.format(templateBgPath, templateOwner) + File.separator;
            String logoPath = MessageFormat.format(templateLogoPath, templateOwner) + File.separator;
            BufferedImageBlock bgBlock = null;
            for (Block block : blocks) {
                if (block.getType() == BlockType.LOGO
                        && block instanceof BufferedImageBlock) {
                    String logoImgName = ((BufferedImageBlock) block).getPath();
                    ((BufferedImageBlock) block).setPath(logoPath + logoImgName);
                    subBlocks.add(block);
                } else if (block.getType() == BlockType.TEXT
                        && block instanceof CommonTextBlock) {
                    subBlocks.add(block);
                } else if (block.getType() == BlockType.BACKGROUND
                        && block instanceof BufferedImageBlock) {
                    bgBlock = (BufferedImageBlock) block;
                    bgBlock.setPath(bgPath + bgBlock.getPath());
                } else if (block.getType() == BlockType.DYNAMIC_TEXT
                        && block instanceof DynamicTextBlock) {
                    handleDynamicText(block, ((DynamicTextBlock) block).getSource(),
                            doorplateEntity, conferenceRoomEntity, conferenceEntities, nextConference);
                    subBlocks.add(block);
                } else if (block.getType() == BlockType.TABLE
                        && block instanceof TableBlock) {
                    int rowDisplayLimits = ((TableBlock) block).getRowDisplayLimits();
                    for (TableBlock.TableColumnBlock tableColumnBlock : ((TableBlock) block).getColumns()) {
                        //fill data to dynamic text block
                        handleDynamicText(tableColumnBlock, tableColumnBlock.getSource(),
                                doorplateEntity, conferenceRoomEntity, conferenceEntities, nextConference);
                        //limit display rows
                        if (tableColumnBlock.getBody().getCellsTextY().size() > rowDisplayLimits) {
                            List<Integer> cellsTextYs = tableColumnBlock.getBody().getCellsTextY();
                            tableColumnBlock.getBody().setCellsTextY(cellsTextYs.subList(0, rowDisplayLimits));
                        }
                        //limit display rows
                        if (tableColumnBlock.getBody().getCellsTexts().size() > rowDisplayLimits) {
                            List<String> cellsTexts = tableColumnBlock.getBody().getCellsTexts();
                            tableColumnBlock.getBody().setCellsTexts(cellsTexts.subList(0, rowDisplayLimits));
                        }
                    }
                    subBlocks.add(block);
                } else if (block.getType() == BlockType.DYNAMIC_IMAGE
                        && block instanceof DynamicImageBlock) {
                    handleDynamicImage(block, ((DynamicImageBlock) block).getSource(),
                            doorplateEntity, conferenceRoomEntity);
                    subBlocks.add(block);
                }
            }
            EpdCategory category = doorplateEntity instanceof CardEntity ? EpdCategory.BLUETOOTH : EpdCategory.WIFI;
            imageEngine.generateImageBinFile(bgBlock, subBlocks, templateSize, binFile, category, templateTypeBo);
            return true;
        } catch (Exception ex) {
            log.error("Generate conference room doorplate image error", ex);
        }
        return false;
    }

    @SuppressWarnings("rawtypes")
    private <T> void handleDynamicText(Block block, DynamicSource source, T doorplateEntity, ConferenceRoomEntity conferenceRoomEntity,
                                       List<ConferenceEntity> conferenceEntities, ConferenceEntity conferenceEntity) {
        DynamicTextHandler handler = DynamicTextHandler.getInstance(block, source);
        if (handler == null) {
            log.warn("Not support dynamic source : " + source.getSource());
            return;
        }
        List<Object> srcObjs = new ArrayList<>(4);
        srcObjs.add(conferenceRoomEntity);
        srcObjs.add(CollectionUtils.isEmpty(conferenceEntities) ? Collections.EMPTY_LIST : conferenceEntities);
        srcObjs.add(doorplateEntity);
        srcObjs.add(conferenceEntity == null ? new ConferenceEntity() : conferenceEntity);
        Object srcObj = DynamicTextHandler.chooseSourceObject(block, source, srcObjs);
        handler.handle(source, srcObj, block);
    }

    @SuppressWarnings("rawtypes")
    private <T> void handleDynamicImage(Block block, DynamicSource source, T doorplateEntity,
                                        ConferenceRoomEntity conferenceRoomEntity) {
        DynamicImageHandler handler = DynamicImageHandler.getInstance(block, source);
        if (handler == null) {
            log.warn("Not support dynamic source : " + source.getSource());
            return;
        }
        List<Object> srcObjs = new ArrayList<>(8);
        srcObjs.add(conferenceRoomEntity);
        srcObjs.add(doorplateEntity);
        Object srcObj = DynamicImageHandler.chooseSourceObject(block, source, srcObjs);
        if (block instanceof DynamicImageBlock && source instanceof DoorplateDynamicSource) {
            ((DynamicImageBlock) block).setPath(templateShareBgPath);
        }
        handler.handle(source, srcObj, block);
    }
}
