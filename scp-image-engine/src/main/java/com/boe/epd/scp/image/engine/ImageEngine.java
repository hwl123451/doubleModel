package com.boe.epd.scp.image.engine;

import ai.onnxruntime.OrtException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.image.engine.draw.BlockDrawer;
import com.boe.epd.scp.image.engine.util.DitherImageUtil;
import com.boe.epd.scp.image.engine.util.ImageUtils;
import com.boe.epd.scp.image.engine.util.SmartImage;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class ImageEngine {
    private static final String DEFAULT_IMAGE_FORMAT = "png";
    private static final int IMAGE_74 = 74;
    private static final int IMAGE_42 = 42;
    private static final int BLE_PACK_LEN = 4800;
    private static final int WIFI_PACK_LEN = 1000;
    @Value("${application.bin-source-keep}")
    private boolean binSourceKeep;
    @Resource
    private BlockDrawer<TextBlock> textBlockDrawer;
    @Resource
    private BlockDrawer<BufferedImageBlock> logoBlockDrawer;
    @Resource
    private BlockDrawer<TableBlock> tableBlockDrawer;

    @Resource
    private SmartImage smartImage;

    /**
     * fill blocks and generate bin file
     *
     * @param bgBlock   buffered image block of background image
     * @param subBlocks sub-blocks filled to the background image
     * @param size      epd screen size
     * @param binFile   target bin file
     * @param category  epd category
     * @throws ImageEngineException exception thrown by image engine
     */
    public void generateImageBinFile(BufferedImageBlock bgBlock,
                                     List<Block> subBlocks, int size, File binFile, EpdCategory category, TemplateTypeBo templateTypeBo) throws ImageEngineException {
        if (bgBlock == null) {
            throw new IllegalArgumentException("Background block must not be null");
        }
        if (binFile == null) {
            throw new IllegalArgumentException("Bin file must not be null");
        }
        //fill blocks and generate new image

        BufferedImage image = generateImage(bgBlock, subBlocks);
        if (image == null) {
            throw new ImageEngineException("Failed to generate image");
        }
        //generate bin file for image
        try {
            FileUtils.createParentDirectories(binFile);
            String absolutePath = binFile.getAbsolutePath();
            binFile = !absolutePath.endsWith(".bin") ? new File(absolutePath + ".bin") : binFile;
            String pngPath = binFile.getAbsolutePath().replace(".bin", ".png");
            //draw png at the same time, for debug
            if (binSourceKeep) {
                ImageIO.write(image, "png", new File(pngPath));
            }

            if (category == EpdCategory.WIFI) {
                int mode = size <= IMAGE_74 ? ImageUtils.MODE_74 : ImageUtils.MODE_MASTER_SLAVE;
                templateTypeBo.setMode(mode);
                templateTypeBo.setPackLen(WIFI_PACK_LEN);
            }

            generateBinFile(image, binFile, templateTypeBo);
        } catch (Exception ex) {
            log.error("Generate bin file error", ex);
            throw new ImageEngineException(ex);
        }
    }

    /**
     * fill blocks and generate new image
     *
     * @param bgBlock   buffered image block of background image
     * @param subBlocks sub-blocks filled to the background image
     * @return new image
     * @throws ImageEngineException exception thrown by image engine
     */
    public BufferedImage generateImage(BufferedImageBlock bgBlock,
                                       List<Block> subBlocks) throws ImageEngineException {
        BufferedImage img = null;
        try {
            BufferedImage bgImage = bgBlock.getBufferedImage();
            img = copy(bgImage);
            if (CollectionUtils.isEmpty(subBlocks)) {
                return img;
            }
            for (Block subBlock : subBlocks) {
                drawBlock(img, subBlock);
            }
        } catch (ImageEngineException ex1) {
            log.error("Generate image error", ex1);
            throw ex1;
        } catch (Exception ex2) {
            log.error("Generate image error", ex2);
            throw new ImageEngineException(ex2);
        } finally {
            if (img != null) {
                img.getGraphics().dispose();
            }
        }
        try {
            log.error("开始绘图");
            ImageIO.write(img,"PNG",new File("C:\\Users\\10934849\\Desktop\\新建文件夹\\hwl.png"));
        }catch (IOException e){
            log.warn("绘图失败");
        }

        return img;
    }


    /**
     * generate bin file for image
     *
     * @param image   image
     * @param binFile target bin file
     * @throws IOException io exception thrown by stream
     */
    public void generateBinFile(BufferedImage image, File binFile, TemplateTypeBo templateTypeBo) throws IOException {
        byte[] imageBytes = ImageUtils.getCompressImage(image, templateTypeBo);
        if(imageBytes==null){
            log.error("图片数据为空");
        }
        try (FileOutputStream stream = new FileOutputStream(binFile)) {
            stream.write(imageBytes);
        }
    }

    public void resizeImage(File source, File target, Integer height, Integer width, String colorValue) throws ImageEngineException {
        try (FileOutputStream stream = new FileOutputStream(target)) {
            BufferedImage sourceImg = ImageIO.read(source);
            BufferedImage targetImg = copy(sourceImg, width, height);
//            targetImg = optimizeImage(targetImg, colorValue);
            ImageIO.write(targetImg, DEFAULT_IMAGE_FORMAT, stream);
        } catch (Exception e) {
            log.error("Resize image error", e);
            throw new ImageEngineException(e);
        }
    }

    public BufferedImage optimizeImage(BufferedImage src, String colorValue) throws OrtException {
        if (colorValue == null || !smartImage.needDither(src)) {
            return src;
        }
        JSONArray jsonArray = JSON.parseArray(colorValue);
        List<Color> colors = jsonArray.stream().map(o -> ((JSONObject) o).getInteger("value")).map(Color::new).collect(Collectors.toList());
        if (colors.size() == 7) {
            colors.remove(new Color(-32768));
        }
        Color[] palette = colors.toArray(new Color[]{});
        BufferedImage image = smartImage.segmentImage(src, palette);
        return DitherImageUtil.ditherImage(image, palette);
    }

    private BufferedImage copy(BufferedImage src) {
        return copy(src, src.getWidth(), src.getHeight());
    }

    private BufferedImage copy(BufferedImage src, int width, int height) {
        BufferedImage copy = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(src, 0, 0, copy.getWidth(), copy.getHeight(), null);
        g.dispose();
        return copy;
    }

    private void drawBlock(BufferedImage bgImg, Block block) throws ImageEngineException {
        BlockType type = block.getType();
        switch (type) {
            case TEXT:
            case DYNAMIC_TEXT:
                textBlockDrawer.draw(bgImg, (TextBlock) block);
                break;
            case LOGO:
            case DYNAMIC_IMAGE:
                logoBlockDrawer.draw(bgImg, (BufferedImageBlock) block);
                break;
            case TABLE:
                tableBlockDrawer.draw(bgImg, (TableBlock) block);
                break;
            case BACKGROUND:
                break;
            default:
                log.warn("Not support block : " + block.getType());
        }
    }

}
