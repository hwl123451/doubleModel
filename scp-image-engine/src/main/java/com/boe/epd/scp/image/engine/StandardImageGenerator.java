package com.boe.epd.scp.image.engine;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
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
public class StandardImageGenerator {
    @Value("${application.template-bg-path}")
    protected String templateBgPath;
    @Value("${application.template-logo-path}")
    protected String templateLogoPath;
    @Resource
    protected ImageEngine imageEngine;
    @Resource
    protected BlockParser blockParser;

    /**
     * generate bin file from template and blocks
     *
     * @param templateSize     template size
     * @param templateBlocks   template blocks, json format
     * @param templateOwner    user id of template
     * @param textBlockStrings blocks to fill, json format
     * @param bgImgName        background image file name
     * @param binFilePath      target bin file path
     * @param category         epd category
     * @return wether to generate
     */
    public boolean generateFromTemplate(Integer templateSize, String templateBlocks, String templateOwner,
                                        String textBlockStrings, String bgImgName, String binFilePath, EpdCategory category, TemplateTypeBo templateTypeBo) {
        try {
            if (templateSize == null) {
                throw new IllegalArgumentException("Template size must not be null");
            }
            if (StringUtils.isEmpty(bgImgName)) {
                throw new IllegalArgumentException("Background image name must not be null");
            }
            if (StringUtils.isEmpty(templateOwner)) {
                throw new IllegalArgumentException("Template owner must not be null");
            }
            if (StringUtils.isEmpty(binFilePath)) {
                throw new IllegalArgumentException("Bin file path must not be null");
            }
            //parse blocks
            List<Block> blocks = blockParser.parseFromBlockJson(templateBlocks, bgImgName);
            log.error("进入模板产生");
            return generateFromTemplate(templateSize, templateOwner,
                    blocks, textBlockStrings, new File(binFilePath), category,templateTypeBo);
        } catch (Exception ex) {
            log.error("Generate image error", ex);
        }
        return false;
    }

    /**
     * generate bin file from template and blocks
     *
     * @param templateSize     template size
     * @param templateOwner    user id of template
     * @param blocks           template blocks
     * @param textBlockStrings blocks to fill, json format
     * @param binFile          target bin file
     * @param category         epd category
     * @return wether to generate
     */
    public boolean generateFromTemplate(Integer templateSize, String templateOwner,
                                        List<Block> blocks,
                                        String textBlockStrings, File binFile, EpdCategory category,TemplateTypeBo templateTypeBo) {
        try {
            if (templateSize == null) {
                throw new IllegalArgumentException("Template size must not be null");
            }
            if (CollectionUtils.isEmpty(blocks)) {
                throw new IllegalArgumentException("Blocks must not be null");
            }
            if (binFile == null) {
                throw new IllegalArgumentException("Target bin file must not be null");
            }
            List<Block> subBlocks = new ArrayList<>();
            String bgPath = MessageFormat.format(templateBgPath, templateOwner) + File.separator;
            String logoPath = MessageFormat.format(templateLogoPath, templateOwner) + File.separator;
            List<String> textBlockValues = StringUtils.isEmpty(textBlockStrings) ? Collections.emptyList() :
                    JSONObject.parseObject(textBlockStrings, new TypeReference<>() {
                    });
            BufferedImageBlock bgBlock = null;
            int textIndex = 0;
            String text;
            for (Block block : blocks) {
                if (block.getType() == BlockType.LOGO
                        && block instanceof BufferedImageBlock) {
                    String logoImgName = ((BufferedImageBlock) block).getPath();
                    ((BufferedImageBlock) block).setPath(logoPath + logoImgName);
                    subBlocks.add(block);
                } else if (block.getType() == BlockType.TEXT
                        && block instanceof CommonTextBlock) {
                    if (CollectionUtils.isNotEmpty(textBlockValues)
                            && textIndex + 1 < textBlockValues.size()) {
                        //fill text block values
                        text = textBlockValues.get(textIndex + 1);
                        if (StringUtils.isEmpty(text) || "null".equals(text)) {
                            text = "";
                        }
                        ((CommonTextBlock) block).setText(text);
                        textIndex++;
                    }
                    subBlocks.add(block);
                } else if (block.getType() == BlockType.BACKGROUND
                        && block instanceof BufferedImageBlock) {
                    bgBlock = (BufferedImageBlock) block;
                    bgBlock.setPath(bgPath + bgBlock.getPath());
                }
            }
            imageEngine.generateImageBinFile(bgBlock, subBlocks, templateSize, binFile, category,templateTypeBo);
            return true;
        } catch (Exception ex) {
            log.error("Generate image error", ex);
        }
        return false;
    }

}
