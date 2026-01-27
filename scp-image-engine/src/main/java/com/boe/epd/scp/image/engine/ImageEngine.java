package com.boe.epd.scp.image.engine;

import ai.onnxruntime.OrtException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.image.engine.block.*;
import com.boe.epd.scp.image.engine.draw.BlockDrawer;
import com.boe.epd.scp.image.engine.util.DitherImageUtil;
import com.boe.epd.scp.image.engine.util.FileFlushUtil;
import com.boe.epd.scp.image.engine.util.ImageUtils;
import com.boe.epd.scp.image.engine.util.SmartImage;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.sun.jna.Native;
import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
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


//    public void generateImageBinFile(BufferedImageBlock bgBlock,
//                                     List<Block> subBlocks,
//                                     int size,
//                                     File binFile,
//                                     EpdCategory category,
//                                     TemplateTypeBo templateTypeBo) throws ImageEngineException {
//
//        if (bgBlock == null) {
//            throw new IllegalArgumentException("Background block must not be null");
//        }
//        if (binFile == null) {
//            throw new IllegalArgumentException("Bin file must not be null");
//        }
//
//        BufferedImage image = generateImage(bgBlock, subBlocks);
//        if (image == null) {
//            throw new ImageEngineException("Failed to generate image");
//        }
//
//        try {
//            FileUtils.createParentDirectories(binFile);
//
//            String absolutePath = binFile.getAbsolutePath();
//            binFile = !absolutePath.endsWith(".bin") ? new File(absolutePath + ".bin") : binFile;
//
//            // 1. 构造临时文件：同目录、同名加 .tmp
//            File tmpFile = new File(binFile.getAbsolutePath() + ".tmp");
//
//            String pngPath = binFile.getAbsolutePath().replace(".bin", ".png");
//            if (binSourceKeep) {
//                ImageIO.write(image, "png", new File(pngPath));
//            }
//
//            if (category == EpdCategory.WIFI) {
//                int mode = size <= IMAGE_74 ? ImageUtils.MODE_74 : ImageUtils.MODE_MASTER_SLAVE;
//                templateTypeBo.setMode(mode);
//                templateTypeBo.setPackLen(WIFI_PACK_LEN);
//            }
//
//            // 2. 先往临时文件写 bin
//           // generateBinFile(image, tmpFile, templateTypeBo);
//
//            // 3. 强制刷盘（Java 没有 C# 的 Move(true)，手动 sync）
//            // 2. 先往临时文件写 bin
//            generateBinFile(image, tmpFile, templateTypeBo);
//
//// 3. 强制刷盘（Java 没有 C# 的 Move(true)，手动 sync）
//            try (FileOutputStream fos = new FileOutputStream(tmpFile, true)) {
//                fos.getFD().sync();   // 保证 OS 写盘完成
//            }
//
//// 4. 原子改名：临时文件 -> 正式文件
//            boolean ok = tmpFile.renameTo(binFile);
//            if (!ok) {
//                throw new IOException("原子改名失败: " + tmpFile + " -> " + binFile);
//            }
//
//        } catch (Exception ex) {
//            log.error("Generate bin file error", ex);
//            throw new ImageEngineException(ex);
//        }
//    }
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


        return img;
    }


    /**
     * generate bin file for image
     *
     * @param image   image
     * @param binFile target bin file
     * @throws IOException io exception thrown by stream
     */
//    public void generateBinFile(BufferedImage image, File binFile, TemplateTypeBo templateTypeBo) throws IOException {
//        byte[] imageBytes = ImageUtils.getCompressImage(image, templateTypeBo);
//        if(imageBytes==null){
//            log.error("图片数据为空");
//        }
//        try (FileOutputStream stream = new FileOutputStream(binFile)) {
//            stream.write(imageBytes);
//        }
//    }
    public void generateBinFile(BufferedImage image,
                                File binFile,
                                TemplateTypeBo templateTypeBo) throws IOException {

        byte[] imageBytes = ImageUtils.getCompressImage(image, templateTypeBo);
        if (imageBytes == null || imageBytes.length == 0) {
            log.error("图片数据为空");
            throw new IOException("图片数据为空");
        }

        /* 1. 以独占方式打开（CREATE 保证文件存在）*/
        try (FileChannel channel = FileChannel.open(binFile.toPath(),
                StandardOpenOption.WRITE,
                StandardOpenOption.CREATE);
                /* 2. 拿到独占锁（阻塞直到成功）*/
             FileLock lock = channel.lock()) {          // 若想非阻塞改用 tryLock()

            /* 3. 直接写入 channel */
            channel.write(ByteBuffer.wrap(imageBytes));

            /* 4. 可选：如果新数据比原文件短，截断尾部 */
            channel.truncate(imageBytes.length);

        } /* 5. try-with-resources 自动释放锁并关闭 channel */
    }

//    public void generateBinFile(BufferedImage image,
//                                File binFile,
//                                TemplateTypeBo templateTypeBo) throws IOException {
//        // 1. 压缩图片为字节数组（你的业务逻辑）
//        byte[] imageBytes = ImageUtils.getCompressImage(image, templateTypeBo);
//        if (imageBytes == null || imageBytes.length == 0) {
//            log.error("图片压缩后数据为空");
//            throw new IOException("压缩后图片数据为空");
//        }
//
//        // 2. 创建唯一临时文件（避免并发冲突）
//        String tmpFileName = binFile.getName() + ".tmp";
//        File tmpFile = new File(binFile.getParentFile(), tmpFileName);
//        if (tmpFile.exists()) {
//            Files.delete(tmpFile.toPath()); // 确保临时文件不存在
//        }
//
//        // 3. 写入数据 + 强制刷盘（跨平台）
//        try (FileOutputStream stream = new FileOutputStream(tmpFile)) {
//            stream.write(imageBytes);
//        } catch (IOException e) {
//            throw new IOException("写入临时文件失败: " + tmpFile.getAbsolutePath(), e);
//        }
//
//        // 4. 原子重命名（替代renameTo，跨平台可靠）
//        Path tmpPath = tmpFile.toPath();
//        Path binPath = binFile.toPath();
//        try {
//            Files.move(tmpPath, binPath,
//                    StandardCopyOption.REPLACE_EXISTING,  // 覆盖目标文件
//                    StandardCopyOption.ATOMIC_MOVE);     // 原子操作，保证一致性
//        } catch (IOException e) {
//            throw new IOException(
//                    "文件原子重命名失败：" + tmpFile + " -> " + binFile +
//                            "，可能被防病毒软件锁定或权限不足", e);
//        }
//
//        // 5. （可选）Windows下短暂等待，应对AV扫描延迟（兜底）
//        if (FileFlushUtil.isWindows()) {
//            try {
//                Thread.sleep(50); // 50ms足够AV完成轻量扫描
//            } catch (InterruptedException e) {
//                Thread.currentThread().interrupt();
//            }
//        }
//
//        // 6. 校验文件内容（确保写入成功，生产环境建议保留）
//        byte[] verifyBytes;
//        try {
//            verifyBytes = Files.readAllBytes(binPath);
//        } catch (IOException e) {
//            throw new IOException("读取文件内容失败: " + binFile.getAbsolutePath(), e);
//        }
//
//        if (!Arrays.equals(imageBytes, verifyBytes)) {
//            log.error("文件内容校验失败！写入长度：{}，实际长度：{}",
//                    imageBytes.length, verifyBytes.length);
//            throw new IOException("文件写入后内容不一致，可能存在缓存或锁定问题");
//        }
//
//        log.info("文件写入成功并验证：{}", binFile.getAbsolutePath());
//    }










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
