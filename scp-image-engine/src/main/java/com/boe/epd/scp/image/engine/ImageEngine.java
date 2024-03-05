package com.boe.epd.scp.image.engine;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.image.engine.draw.BlockDrawer;
import com.boe.epd.scp.image.engine.util.DitherImageUtil;
import com.boe.epd.scp.image.engine.util.ImageUtils;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.mapper.TemplateTypeMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.tensorflow.Session;
import org.tensorflow.Tensor;
import org.tensorflow.ndarray.FloatNdArray;
import org.tensorflow.ndarray.NdArrays;
import org.tensorflow.ndarray.Shape;
import org.tensorflow.types.TFloat32;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.IntFunction;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class ImageEngine {
    private static final String DEFAULT_IMAGE_FORMAT = "jpg";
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
    TfRunnerProvider tfRunnerProvider;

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

        BufferedImage image = generateImage(bgBlock, subBlocks, templateTypeBo);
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
            int mode = size == IMAGE_42 ? ImageUtils.MODE_NORMAL : size <= IMAGE_74 ? ImageUtils.MODE_74 :
                    category == EpdCategory.BLUETOOTH ? ImageUtils.MODE_NORMAL : ImageUtils.MODE_MASTER_SLAVE;
            int packLen = category == EpdCategory.BLUETOOTH ? BLE_PACK_LEN : WIFI_PACK_LEN;
            generateBinFile(image, binFile, mode, packLen, templateTypeBo);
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
                                       List<Block> subBlocks, TemplateTypeBo templateTypeBo) throws ImageEngineException {
        BufferedImage img = null;
        try {
            BufferedImage bgImage = bgBlock.getBufferedImage();
            boolean needDither = needDither(bgImage);
            if (needDither) {
                String colorValue = templateTypeBo.getColorValue();
                JSONArray jsonArray = JSON.parseArray(colorValue);
                Color[] palette = jsonArray.stream().map(o -> ((JSONObject) o).getInteger("value")).map(Color::new).collect(Collectors.toList()).toArray(new Color[]{});
                img = DitherImageUtil.ditherImage(bgImage, palette);
            } else {
                img = copy(bgImage);
            }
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
        return img;
    }

    private boolean needDither(BufferedImage image) {
        BufferedImage resize = resizeImage(image);
        Session.Runner runner = tfRunnerProvider.getBinaryRunner();
        int width = resize.getWidth();
        int height = resize.getHeight();
        FloatNdArray floatNdArray = NdArrays.ofFloats(org.tensorflow.ndarray.Shape.of(1, 160, 160, 3));
        FloatNdArray floatNdArray1 = NdArrays.ofFloats(org.tensorflow.ndarray.Shape.of(160, 160, 3));
        for (int i = 0; i < height; i++) {
            FloatNdArray floatNdArray2 = NdArrays.ofFloats(org.tensorflow.ndarray.Shape.of(160, 3));
            for (int j = 0; j < width; j++) {
                int rgb = resize.getRGB(j, i);
                int rx = (rgb & 0xff0000) >> 16;
                int gx = (rgb & 0xff00) >> 8;
                int bx = (rgb & 0xff);
                FloatNdArray floatNdArray3 = NdArrays.ofFloats(Shape.of(3));
                floatNdArray3.setFloat(rx * 1f / 255, 0);
                floatNdArray3.setFloat(gx * 1f / 255, 1);
                floatNdArray3.setFloat(bx * 1f / 255, 2);
                floatNdArray2.set(floatNdArray3, j);
            }
            floatNdArray1.set(floatNdArray2, i);
        }
        floatNdArray.set(floatNdArray1, 0);
        Tensor<TFloat32> x = TFloat32.tensorOf(floatNdArray);
        Tensor y = runner
                .feed("serving_default_conv2d_input:0", x)
                .fetch("StatefulPartitionedCall:0")
                .run()
                .get(0);
        return y.rawData().asFloats().getFloat(0) > 0.5;
    }

    private BufferedImage resizeImage(BufferedImage image) {
        BufferedImage bufferedImage = new BufferedImage(160, 160, BufferedImage.TYPE_INT_RGB);
        Graphics graphics = bufferedImage.getGraphics();
        graphics.drawImage(image, 0, 0, 160, 160, null);
        graphics.dispose();
        return bufferedImage;
    }

    /**
     * generate bin file for image
     *
     * @param image   image
     * @param binFile target bin file
     * @param mode    mode to convert image to bytes
     * @throws IOException io exception thrown by stream
     */
    public void generateBinFile(BufferedImage image, File binFile, int mode, int packLen, TemplateTypeBo templateTypeBo) throws IOException {
        byte[] imageBytes = ImageUtils.getCompressImage(image, mode, packLen, templateTypeBo);
        try (FileOutputStream stream = new FileOutputStream(binFile)) {
            stream.write(imageBytes);
        }
    }

    public void resizeImage(File source, File target, Integer height, Integer width) throws ImageEngineException {
        try (FileOutputStream stream = new FileOutputStream(target)) {
            BufferedImage sourceImg = ImageIO.read(source);
            BufferedImage targetImg = copy(sourceImg, width, height, sourceImg.getType());
            String format = target.getName().contains(".") ?
                    target.getName().substring(target.getName().lastIndexOf(".") + 1) :
                    DEFAULT_IMAGE_FORMAT;
            ImageIO.write(targetImg, format, stream);
        } catch (Exception e) {
            log.error("Resize image error", e);
            throw new ImageEngineException(e);
        }
    }

    private BufferedImage copy(BufferedImage src) {
        return copy(src, src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
    }

    private BufferedImage copy(BufferedImage src, int width, int height, int imgType) {
        BufferedImage copy = new BufferedImage(width, height, imgType);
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
