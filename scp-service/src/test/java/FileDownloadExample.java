import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

public class FileDownloadExample {

    public static void main(String[] args) {
        try {
            // 目标文件路径
            File targetFile = new File("D:/target/WIFI_7811121274dd.bin");

            // 调用函数下载文件
            downloadFile(targetFile);

            System.out.println("文件下载成功并验证：" + targetFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void downloadFile(File targetFile) throws IOException {
        // 下载文件的 URL
        URL url = new URL("http://localhost:8621/file/bin/WIFI_7811121274dd.bin");
        Path targetPath = targetFile.toPath();
        int retryCount = 0;
        final int maxRetries = 5; // 最大重试次数
        final long retryInterval = 5000; // 重试间隔时间（毫秒）

        while (retryCount < maxRetries) {
            try {
                byte[] downloadedBytes = url.openStream().readAllBytes();
                Files.write(targetPath, downloadedBytes);
                break; // 如果成功，退出循环
            } catch (IOException e) {
                retryCount++;
                System.out.println("下载失败，尝试次数：" + retryCount + "，最大重试次数：" + maxRetries);
                try {
                    TimeUnit.MILLISECONDS.sleep(retryInterval); // 等待指定时间后重试
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IOException("线程中断异常", ie);
                }
            }
        }

        if (retryCount >= maxRetries) {
            throw new IOException("文件下载失败，达到最大重试次数");
        }

        // 校验文件内容（确保下载成功，生产环境建议保留）
        byte[] expectedBytes = Files.readAllBytes(targetPath);
        if (expectedBytes == null || expectedBytes.length == 0) {
            throw new IOException("下载的文件内容为空");
        }

        System.out.println("文件下载成功并验证：" + targetFile.getAbsolutePath());
    }
}