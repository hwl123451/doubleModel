package com.boe.epd.scp.infrastructure.util;
import java.net.URL;
import java.net.MalformedURLException;
public class URLUtils {
    /**
     * 从完整URL中提取主机地址（localhost 或 IP）
     * @param fullUrl 完整的URL字符串，如 http://localhost:8621/file/bin/c120d7814ae1.bin
     * @return 主机地址，如 "localhost" 或 "10.234.221.2"
     * @throws MalformedURLException 如果URL格式无效
     */
    public static String extractHost(String fullUrl) throws MalformedURLException {
        URL url = new URL(fullUrl);
        return url.getHost();
    }

    /**
     * 从完整URL中提取端口号
     * @param fullUrl 完整的URL字符串，如 http://localhost:8621/file/bin/c120d7814ae1.bin
     * @return 端口号，如 8621。如果URL未指定端口，返回-1
     * @throws MalformedURLException 如果URL格式无效
     */
    public static int extractPort(String fullUrl) throws MalformedURLException {
        URL url = new URL(fullUrl);
        int port = url.getPort();
        return port == -1 ? url.getDefaultPort() : port;
    }

    /**
     * 从完整URL中提取路径部分
     * @param fullUrl 完整的URL字符串，如 http://localhost:8621/file/bin/c120d7814ae1.bin
     * @return URL路径，如 "/file/bin/c120d7814ae1.bin"
     * @throws MalformedURLException 如果URL格式无效
     */
    public static String extractPath(String fullUrl) throws MalformedURLException {
        URL url = new URL(fullUrl);
        return url.getPath();
    }
}
