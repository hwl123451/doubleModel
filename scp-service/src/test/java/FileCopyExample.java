import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class FileCopyExample {

    public static void generateBinFile(File src, File dst) throws IOException {
        if (!src.exists()) throw new IOException("源文件不存在: " + src);

        Path tmp = dst.toPath().resolveSibling(dst.getName() + ".tmp");
        Files.copy(src.toPath(), tmp, StandardCopyOption.REPLACE_EXISTING);

        int retries = 10;
        for (int i = 1; i <= retries; i++) {
            try {
                Files.move(tmp, dst.toPath(),
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
                System.out.println(System.currentTimeMillis() + " 复制成功 -> " + dst.getAbsolutePath());
                return;
            } catch (AccessDeniedException e) {
                if (i == retries)
                    throw new IOException("连续 10 次无法原子替换，文件可能被占用", e);
                try {
                    Thread.sleep(1500);          // 15 s 周期外再等待 1.5 s
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new IOException("线程中断", ie);
                }
            }
        }
    }

    /* --------------- 入口：15 s 调度 --------------- */
    public static void main(String[] args) {
        final File src = new File("D:/JaProject/Smart-card-platform/webApp/file/bin/1.png");
        final File dst = new File("D:/JaProject/Smart-card-platform/webApp/file/bin/WIFI_7811121274dd.bin");

        ScheduledExecutorService pool = Executors.newSingleThreadScheduledExecutor();
        pool.scheduleWithFixedDelay(() -> {
            try {
                generateBinFile(src, dst);
            } catch (Exception e) {
                e.printStackTrace();          // 打印但继续下次调度
            }
        }, 0, 15, TimeUnit.SECONDS);
    }
}