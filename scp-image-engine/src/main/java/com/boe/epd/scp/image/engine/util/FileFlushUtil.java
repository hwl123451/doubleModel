package com.boe.epd.scp.image.engine.util;


import com.sun.jna.platform.win32.*;
import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

public class FileFlushUtil {
    // Windows API 常量定义
    private static final int GENERIC_WRITE = 0x40000000;
    private static final int OPEN_EXISTING = 3;
    private static final int FILE_SHARE_READ = 0x00000001;
    private static final int FILE_SHARE_WRITE = 0x00000002;
    private static final int FILE_ATTRIBUTE_NORMAL = 0x80;

    private static final Kernel32 KERNEL32 = Kernel32.INSTANCE;
    private static final Advapi32 ADVAPI32 = Advapi32.INSTANCE;

    /**
     * 跨平台强制刷盘：Windows调用FlushFileBuffers，Linux调用fsync
     */
    public static void flushToPhysicalDisk(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new IOException("文件不存在：" + file);
        }

        if (isWindows()) {
            flushWindows(file);
        } else {
            flushLinux(file);
        }
    }

    // 判断是否为Windows系统
    public static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    // Windows：通过CreateFile获取句柄，调用FlushFileBuffers刷盘
    private static void flushWindows(File file) throws IOException {
        // 将文件路径转换为Windows宽字符路径
        String filePath = file.getAbsolutePath();
        WinNT.HANDLE handle = KERNEL32.CreateFile(
                filePath,
                GENERIC_WRITE,
                FILE_SHARE_READ | FILE_SHARE_WRITE,
                null,
                OPEN_EXISTING,
                FILE_ATTRIBUTE_NORMAL,
                null
        );

        // 检查句柄是否有效
        if (WinNT.INVALID_HANDLE_VALUE.equals(handle)) {
            int errorCode = KERNEL32.GetLastError();
            throw new IOException("获取Windows文件句柄失败，错误码：" + errorCode + "，文件：" + filePath);
        }

        try {
            // 调用FlushFileBuffers强制刷物理磁盘
            boolean success = KERNEL32.FlushFileBuffers(handle);
            if (!success) {
                int errorCode = KERNEL32.GetLastError();
                throw new IOException("FlushFileBuffers刷盘失败，错误码：" + errorCode + "，文件：" + filePath);
            }
        } finally {
            // 关闭文件句柄，避免资源泄漏
            KERNEL32.CloseHandle(handle);
        }
    }

    // Linux：通过FileChannel.force(true)调用fsync（刷数据+元数据）
    private static void flushLinux(File file) throws IOException {
        try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.WRITE)) {
            channel.force(true); // true表示同时刷数据和元数据
        }
    }
}