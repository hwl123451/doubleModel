import com.boe.epd.scp.image.engine.util.FileFlushUtil;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileGenerationAndDownloadTest {

    private static final Logger log = Logger.getLogger(FileGenerationAndDownloadTest.class.getName());

    public static void main(String[] args) throws IOException, InterruptedException {
        // 主线程生成文件
        File binFile = new File("D:/JaProject/Smart-card-platform/webApp/file/bin/WIFI_7811121274dd.bin");
        BufferedImage image = createTestImage(); // 创建一个测试图片
        //TemplateTypeBo templateTypeBo = new TemplateTypeBo(); // 填充必要的参数

        // 每隔 5 秒下载一次文件
        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);
        executor.scheduleAtFixedRate(() -> {
            try {
                downloadAndVerifyFile(binFile);
            } catch (IOException e) {
                log.log(Level.SEVERE, "下载和验证文件失败", e);
            }
        }, 0, 5, TimeUnit.SECONDS);

        // 主线程生成文件
        for (int i = 0; i < 10; i++) {
            log.info("开始生成文件: " + (i + 1));
            generateBinFile(new File("D:/JaProject/Smart-card-platform/webApp/file/bin/1.png"),binFile);
            log.info("文件生成完成: " + (i + 1));
            Thread.sleep(1000); // 模拟生成文件的间隔
        }

        executor.shutdown();
    }

    public static void generateBinFile(File sourceFile, File targetFile) throws IOException {
        // 1. 检查源文件是否存在
        if (!sourceFile.exists()) {
            throw new IOException("源文件不存在: " + sourceFile.getAbsolutePath());
        }

        // 2. 创建目标文件的临时文件路径
        String tmpFileName = targetFile.getName() + ".tmp";
        File tmpFile = new File(targetFile.getParentFile(), tmpFileName);

        // 3. 确保临时文件不存在
        if (tmpFile.exists()) {
            Files.delete(tmpFile.toPath());
        }

        // 4. 从源文件读取数据并写入临时文件
        try (FileInputStream inputStream = new FileInputStream(sourceFile);
             FileOutputStream outputStream = new FileOutputStream(tmpFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        } catch (IOException e) {
            throw new IOException("写入临时文件失败: " + tmpFile.getAbsolutePath(), e);
        }

        // 5. 原子重命名临时文件为目标文件
        Path tmpPath = tmpFile.toPath();
        Path targetPath = targetFile.toPath();
        int retryCount = 0;
        final int maxRetries = 5;

        while (retryCount < maxRetries) {
            try (FileChannel targetChannel = FileChannel.open(targetPath, StandardOpenOption.WRITE)) {
                FileLock lock = targetChannel.lock();
                try {
                    Files.move(tmpPath, targetPath,
                            StandardCopyOption.REPLACE_EXISTING,  // 覆盖目标文件
                            StandardCopyOption.ATOMIC_MOVE);     // 原子操作，保证一致性
                    break; // 如果成功，退出循环
                } finally {
                    lock.release();
                }
            } catch (IOException e) {
                retryCount++;
                if (retryCount >= maxRetries) {
                    throw new IOException(
                            "文件原子重命名失败：" + tmpFile + " -> " + targetFile +
                                    "，可能被防病毒软件锁定或权限不足", e);
                }
                System.out.println("重命名失败，尝试次数：" + retryCount + "，最大重试次数：" + maxRetries);
                try {
                    Thread.sleep(100); // 等待100ms后重试
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IOException("线程中断异常", ie);
                }
            }
        }

        // 6. 校验文件内容（确保写入成功，生产环境建议保留）
        byte[] sourceBytes = Files.readAllBytes(sourceFile.toPath());
        byte[] targetBytes = Files.readAllBytes(targetPath);

        if (!Arrays.equals(sourceBytes, targetBytes)) {
            throw new IOException("文件写入后内容不一致，可能存在缓存或锁定问题");
        }

        System.out.println("文件写入成功并验证：" + targetFile.getAbsolutePath());
    }

    private static void downloadAndVerifyFile(File binFile) throws IOException {
        URL url = new URL("http://localhost:8621/file/bin/WIFI_7811121274dd.bin");
        byte[] downloadedBytes = url.openStream().readAllBytes();

        byte[] expectedBytes = Files.readAllBytes(binFile.toPath());

        if (Arrays.equals(downloadedBytes, expectedBytes)) {
            log.info("文件下载并验证成功");
        } else {
            log.severe("文件下载后内容不一致");
        }
    }

    private static BufferedImage createTestImage() {
        // 创建一个简单的测试图片
        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 100; x++) {
            for (int y = 0; y < 100; y++) {
                image.setRGB(x, y, (x + y) % 256);
            }
        }
        return image;
    }
}